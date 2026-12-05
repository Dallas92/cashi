# Fee Workflow Service

A REST API that calculates, charges and records the fee for a transaction. It is built with Kotlin and Spring Boot, and the fee is processed by a durable [Restate](https://restate.dev/) workflow, so a crash or a retry never charges a fee twice.

The service requirements are in [docs/requirements.md](docs/requirements.md); the feature user stories are in [docs/features/](docs/README.md).

## What it does

`POST /transaction/fee` takes a transaction, calculates its fee, charges it, stores the result in PostgreSQL and returns it.

Request:

```json
{
  "transaction_id": "txn_001",
  "amount": 1000,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up"
}
```

Response:

```json
{
  "transaction_id": "txn_001",
  "amount": 1000.00,
  "asset": "USD",
  "asset_type": "FIAT",
  "type": "Mobile Top Up",
  "fee": 1.50,
  "state": "SETTLED - PENDING FEE",
  "rate": 0.0015,
  "created_at": "2023-08-30 15:42:17.610059",
  "description": "Standard fee rate of 0.15%"
}
```

Supported transaction types:

| Type | Rate | Description in the response |
|------|------|-----------------------------|
| Mobile Top Up | 0.15% | Standard fee rate of 0.15% |
| Bill Payment | 0.25% | Standard fee rate of 0.25% |
| International Transfer | 1.5% | Premium fee rate of 1.5% |

Assets: `USD` and `EUR` are `FIAT`; `BTC`, `ETH` and `USDT` are `CRYPTO`. The asset must match `asset_type`. Amounts are positive, have at most two decimals and are at most 1,000,000,000; the fee is rounded half up to two decimals.

## Architecture

```mermaid
flowchart LR
    client([API client / Swagger UI])

    subgraph app[Spring Boot application]
        direction TB
        api[FeeController]
        calc[FeeCalculatorService<br/>+ one FeeRule per type]
        rec[FeeTransactionService]
        wf[FeeWorkflow]
    end

    restate[(Restate server)]
    db[(PostgreSQL<br/>schema feew)]

    client -->|POST /transaction/fee| api
    api -->|validate| calc
    api -->|start and attach| restate
    restate -->|durable steps| wf
    wf --> calc
    wf --> rec
    rec --> db
```

How a request flows:

1. The client sends the request with basic authentication. Spring Security rejects a request without valid credentials with 401.
2. The controller validates the request (400 on a bad field, amount or asset) before anything else, so a bad request never reaches Restate.
3. The controller starts the `FeeWorkflow` in Restate, keyed by `transaction_id`, and waits for its result.
4. The workflow runs three durable steps: **calculate** the fee, **charge** it (simulated), **record** the result in PostgreSQL. Restate journals each step, so a finished step is never run again after a crash or retry.
5. The controller maps the workflow result to the response. If Restate is down or too slow it answers 503.

More diagrams (sequence of a request, data model) and a description of each component are in [docs/architecture.md](docs/architecture.md).

## Getting started

Requirements: Java 21 and Docker (Docker Desktop on Mac, Docker Engine with the compose plugin on Linux). Everything else, including Maven, comes with the project.

1. Start PostgreSQL and the Restate server (database `cashi`, schema `feew`, user `user`, password `password`; data is kept in memory and wiped when the containers stop):

   ```bash
   docker compose up -d
   ```

2. Run the application. It creates the schema with Liquibase and registers itself with Restate:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Send a request (the credentials are explained in [Authentication](#authentication)):

   ```bash
   curl -u fee-client:fee-secret -X POST localhost:8080/transaction/fee -H 'content-type: application/json' \
     -d '{"transaction_id":"txn_001","amount":1000,"asset":"USD","asset_type":"FIAT","type":"Mobile Top Up"}'
   ```

   Sending the same request again returns the same response and does not charge again.

4. Stop the containers when you are done:

   ```bash
   docker compose down
   ```

Ports: application 8080, Restate ingress 8081, Restate admin 9070, the application's Restate endpoint 9080, PostgreSQL 5432.

### Configuration

| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | `jdbc:postgresql://localhost:5432/cashi`, `user`, `password` | Database connection |
| `API_USERNAME`, `API_PASSWORD` | `fee-client`, `fee-secret` | Credentials callers must send |
| `RESTATE_INGRESS_URL` | `http://localhost:8081` | Where the app starts workflows |
| `RESTATE_SDK_PORT` | `9080` | Port of the app's Restate endpoint |
| `RESTATE_ADMIN_URL` | `http://localhost:9070` | Restate admin API used to register the app |
| `RESTATE_SERVICE_URI` | `http://host.docker.internal:9080` | Address Restate uses to reach the app's endpoint |
| `LOG_LEVEL`, `APP_LOG_LEVEL` | `INFO`, `INFO` | Log level for everything, and for the application's own `com.cashi.feew` packages |
| `FEE_WORKFLOW_TIMEOUT` | `10s` | How long a request waits for the workflow before answering 503 |
| `SWAGGER_ENABLED` | `true` | Set to `false` to turn off Swagger UI and the OpenAPI spec |

The application registers itself with Restate on startup (admin API on port 9070, the app's endpoint on 9080, reached by the container through `host.docker.internal`). If Restate is not running the app still starts and logs a warning; set `restate.registration.enabled=false` to skip registration.

## Running the tests

```bash
./mvnw test
```

No database or Restate is needed: tests use an in-memory H2 database in PostgreSQL mode, and the BDD scenarios use an in-process stand-in for the workflow. The suite has unit tests, controller tests (`@WebMvcTest`), database tests (`@DataJpaTest`) and Cucumber scenarios;

The BDD scenarios are plain Given / When / Then files in `src/test/resources/features`: fee calculation, the sample request and response, request validation, authentication, idempotency and transaction types. They can be read without knowing Kotlin. The steps are in `src/test/kotlin/com/cashi/feew/bdd`.

To check the real Restate round trip by hand, start the stack as in [Getting started](#getting-started) and send the request above. To call the workflow directly in Restate (the key in the path is the `transaction_id`; a second `run` for the same key returns 409, fetch the stored result with `attach`):

```bash
curl -X POST localhost:8081/FeeWorkflow/txn_001/run -H 'content-type: application/json' \
  -d '{"transactionId":"txn_001","amount":"1000","asset":"USD","assetType":"FIAT","type":"MOBILE_TOP_UP"}'
curl localhost:8081/restate/workflow/FeeWorkflow/txn_001/attach
```

## Sample requests

[src/test/resources/requests/](src/test/resources/requests) has ready-made requests in three files: `happy-path.http` (the challenge sample, a repeat, each transaction type, rounding, the maximum amount, health and OpenAPI), `validation-errors.http` (400 cases) and `other-errors.http` (409 conflict, missing credentials, an unavailable Restate). Open them in IntelliJ IDEA (or any editor with an HTTP client) and run the requests in order.

## Authentication

`POST /transaction/fee` needs basic authentication, because other services call it. **Every request must include the credentials** in the standard `Authorization: Basic <base64(user:password)>` header (`curl -u user:password` sets it for you); they are not part of the JSON body. The credentials the service accepts are placeholders in `application.yaml` with the defaults `fee-client` / `fee-secret`; set `API_USERNAME` and `API_PASSWORD` to change them. Without the header, or with wrong credentials, the API answers 401 with the error code `UNAUTHORIZED`.

Swagger UI, the OpenAPI spec and `/actuator/health` are open. Set `API_USERNAME` and `API_PASSWORD` before using the service anywhere real; the defaults are public in the repository.

## API documentation

With the application running, Swagger UI is at http://localhost:8080/swagger-ui.html and the OpenAPI spec at http://localhost:8080/v3/api-docs. In Swagger UI, click **Authorize**, enter the user and password, and "Try it out" sends them with each request (the login is kept across page reloads). Set `SWAGGER_ENABLED=false` (for example in production) to turn Swagger off; then both paths return 404.

Errors share one JSON shape, `{"error": "...", "message": "...", "details": [...]}`. A bad or malformed request is a 400 (`VALIDATION_ERROR` names the field, `MALFORMED_REQUEST` covers broken JSON and unknown values), missing or wrong credentials are a 401, a `transaction_id` reused with different details is a 409 `TRANSACTION_CONFLICT`, a failed workflow is a 500 and an unreachable or slow Restate is a 503. The full table of status codes and error codes is in [docs/features/02-api-contract/spec.md](docs/features/02-api-contract/spec.md).

## Logging and tracing

Every log line written while handling a request carries the trace ID and span ID, for example `[663f1c2a9b7d4e10a1b2c3d4e5f60718,a1b2c3d4e5f60718] Calculating fee for transaction txn_001`. A request without a `traceparent` header gets a new trace; one with it continues that trace. Every response, including a 401, returns its trace ID in the `X-Trace-Id` header, so a caller can quote it when reporting a problem. Sampling is 100% (`management.tracing.sampling.probability`).

## Design decisions and trade-offs

- **The charge is simulated.** There is no payment system to call, so the charge step only returns a reference (`charge_<transaction_id>`). It is a real durable step, so a real payment call can replace it without changing the workflow.
- **Idempotency by `transaction_id`.** The workflow key is the `transaction_id`. Submitting the same one again attaches to the first run and returns its stored result: one charge, one row. Restate keeps a finished workflow for only 24 hours by default, so the workflow also looks the `transaction_id` up in the database first: if a row exists it returns that stored result without charging, however long ago it was recorded. The same details written differently (`1000` and `1000.00`) are a repeat and get the stored result. Different details under an already used id are a conflict: the API answers 409 `TRANSACTION_CONFLICT`, charges nothing and leaves the stored row unchanged.
- **Rounding.** The fee is rounded half up to two decimals, for fiat and crypto alike (`rate` stays exact, for example 0.0015). Amounts with more than two decimals are rejected rather than rounded.
- **Validate first, then start the workflow.** The controller checks the request before calling Restate, so bad input is a fast 400 and nothing is charged. The workflow checks again, and a validation failure inside it is a terminal error that Restate does not retry.
- **Fail clearly when Restate is down.** The request waits for the workflow at most `FEE_WORKFLOW_TIMEOUT`, then answers 503 instead of hanging.
- **Strict enums.** `asset`, `asset_type` and `type` are matched exactly (case included); an unknown value is a 400.
- **UTC timestamps.** `created_at` is the time the fee is recorded, taken from an injected UTC clock (which makes it testable) and stored with the row. The record step is journaled by Restate, so a retry returns the same value.
- **Restate SDK on Spring Boot 4.** The workflow uses the SDK's reflection style (no `ctx` parameter), `@Serializable` workflow classes with kotlinx.serialization, and Jackson 2 `databind`, which the SDK still needs next to Spring Boot 4's Jackson 3.
- **Basic authentication with fixed credentials.** Enough for service-to-service calls. The values come from placeholders, but the defaults are public, so real use needs real values (and HTTPS), or a different mechanism.
- **Tests use H2, and the BDD scenarios use a stand-in workflow.** The test suite runs anywhere without Docker. The cost is that Restate's durability (resume after a crash, retry of a failed charge) is not covered by an automated test; the real round trip was checked by hand against Docker Compose.
- **The trace ID is not passed to Restate.** The workflow's own log lines (such as the charge) show a different trace ID than the request.
- **Database data is temporary.** PostgreSQL runs with in-memory storage, so every `docker compose up` starts empty.

## How AI was used

The service was built with Claude Code, working feature by feature:

- Each feature started as a business user story in [docs/features/](docs/README.md), then became one `feature/<name>` branch and one pull request with its own tests.
- [CLAUDE.md](CLAUDE.md) holds the rules the assistant follows: code layout, naming, configuration conventions, how to run and test, and the Git workflow (feature branches only, squash merges, merged only on request).
- The decisions were made by me, not the assistant: the API contract and error codes, the amount limit, a 409 for a reused `transaction_id` with different details, placeholders for every credential, and the extra transaction types and their rates.
- The assistant's output was checked by the tests (unit, controller, database and Cucumber scenarios), by ktlint, and by running the service against the real PostgreSQL and Restate from Docker Compose.

## Project structure

Base package `com.cashi.feew`:

- `controller`, `dto`: REST layer (`FeeApi` holds the mappings and Swagger annotations), payload classes, error handler
- `service`: business logic (`FeeCalculatorService`, `FeeChargeService`, `FeeTransactionService`, `RestateFeeWorkflowService`)
- `fee`: fee rules, one file per transaction type
- `restate`: the `FeeWorkflow`, its serializable input and output, the registration with Restate
- `model`, `exception`: data classes, enums and custom exceptions
- `entity`, `repository`: JPA persistence
- `config`: Spring configuration (security, OpenAPI, clock, trace ID header, Restate)

Database migrations are Liquibase formatted SQL files in `src/main/resources/db/changelog/changes/`. To add a transaction type, add a `TransactionType` value and a `PercentageFeeRule` subclass, and tests; nothing else changes.

## Development

Technology: Kotlin 2.4, Java 21, Spring Boot 4, Maven (wrapper included), PostgreSQL 17, Liquibase, Spring Data JPA, Restate Kotlin SDK, springdoc-openapi, Micrometer Tracing (Brave), Spring Security, Cucumber, ktlint.

### Code style

Kotlin code is checked and formatted with [ktlint](https://pinterest.github.io/ktlint/), configured in `.editorconfig`.

- Format all code: `./mvnw ktlint:format`
- Check only: `./mvnw ktlint:check` (also runs as part of `./mvnw verify`)
- Format automatically on every commit: run this once after cloning

```bash
git config core.hooksPath .githooks
```

The hook in `.githooks/pre-commit` formats the staged Kotlin files and adds them back to the commit.
