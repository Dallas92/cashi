# Fee Workflow Service

A REST API that calculates, charges and records the fee for a transaction, built with Kotlin and Spring Boot. The fee workflow runs on [Restate](https://restate.dev/).

Challenge requirements: [docs/challenge-requirements.md](docs/challenge-requirements.md)

## Status

| Area | State |
|------|-------|
| Fee calculation | Done: Mobile Top Up 0.15%, Bill Payment 0.25%, International Transfer 1.5% (the last two are our own proposal) |
| Database and Liquibase migrations | Done: `feew.fee_transactions` table, entity, repository and service |
| REST endpoint `POST /transaction/fee` | Done: validates the request, runs the fee workflow and returns its result; 503 if Restate is unavailable |
| Restate setup | Done: Restate server in Docker Compose, the app serves a test `PingService` and registers itself. `FeeWorkflow` calculates, charges (simulated) and records a fee as durable steps |

The planned features, with user stories and acceptance criteria, are in [docs/](docs/README.md).

## Tech stack

- Kotlin 2.4, Java 21, Spring Boot 4, Maven (wrapper included)
- PostgreSQL 17 (Docker), Liquibase, Spring Data JPA
- Restate (workflow engine, server in Docker, Kotlin SDK)
- springdoc-openapi (Swagger UI) for API documentation
- Micrometer Tracing (Brave) for trace and span IDs in the logs
- Spring Security for basic authentication
- ktlint for code style

## Architecture

Component, flow and data model diagrams are in [docs/architecture.md](docs/architecture.md).

## Getting started

Requirements: Java 21 and Docker Desktop.

Start the database and the Restate server (database `cashi`, schema `feew`, user `user`, password `password`; data is kept in memory and wiped when the containers stop):

```bash
docker compose up -d
```

Run the application (Restate must be running for `POST /transaction/fee`; the Restate ingress address is `RESTATE_INGRESS_URL`, default `http://localhost:8081`, and `FEE_WORKFLOW_TIMEOUT`, default `10s`, limits how long a request waits for the workflow):

```bash
./mvnw spring-boot:run
```

Run the tests (no database or Restate needed: they use an in-memory H2 database and a stand-in for the workflow). They include the Cucumber scenarios in `src/test/resources/features`, written as readable Given / When / Then steps:

```bash
./mvnw test
```

On startup the app registers itself with Restate (admin API on port 9070, the app's Restate endpoint on port 9080, reached by the container through `host.docker.internal`). To check it, call the test service through the Restate ingress (port 8081):

```bash
curl -X POST localhost:8081/PingService/ping
```

To run the fee workflow directly (the key in the path is the `transaction_id`; a second `run` for the same key returns 409, fetch the stored result with `attach`):

```bash
curl -X POST localhost:8081/FeeWorkflow/txn_001/run -H 'content-type: application/json' \
  -d '{"transactionId":"txn_001","amount":"1000","asset":"USD","assetType":"FIAT","type":"MOBILE_TOP_UP"}'
curl localhost:8081/restate/workflow/FeeWorkflow/txn_001/attach
```

If Restate is not running the app still starts and logs a warning; set `restate.registration.enabled=false` to skip registration.

Stop the containers:

```bash
docker compose down
```

## Authentication

`POST /transaction/fee` needs basic authentication, because other services call it. **Every request must include the credentials** in the standard `Authorization: Basic <base64(user:password)>` header (`curl -u user:password` sets it for you); they are not part of the JSON body. The credentials the service accepts are placeholders in `application.yaml` (`spring.security.user.name` and `spring.security.user.password`) with the defaults `fee-client` / `fee-secret`; set the `API_USERNAME` and `API_PASSWORD` environment variables to change them. Without the header, or with wrong credentials, the API answers 401 with the error code `UNAUTHORIZED`. Example request with the default credentials:

```bash
curl -u fee-client:fee-secret -X POST localhost:8080/transaction/fee -H 'content-type: application/json' \
  -d '{"transaction_id":"txn_001","amount":1000,"asset":"USD","asset_type":"FIAT","type":"Mobile Top Up"}'
```

Swagger UI, the OpenAPI spec and `/actuator/health` are open. In Swagger UI, click **Authorize**, enter the same user and password, and "Try it out" sends them with each request (the login is kept across page reloads). Set `API_USERNAME` and `API_PASSWORD` before using the service anywhere real; the defaults are public in the repository.

## Logging

Every log line written while handling a request carries the trace ID and span ID, for example `[663f1c2a9b7d4e10a1b2c3d4e5f60718,a1b2c3d4e5f60718] Calculating fee for transaction txn_001`. A request without a `traceparent` header gets a new trace; one with it continues that trace. Every response, including a 401, returns its trace ID in the `X-Trace-Id` header, so a caller can quote it when reporting a problem. The trace ID is not passed on to the Restate workflow yet, so the workflow's own log lines (such as the charge) show a different one. Sampling is 100% (`management.tracing.sampling.probability`).

## API documentation

With the application running (requests sent from Swagger UI need the credentials too, see [Authentication](#authentication)), Swagger UI is at http://localhost:8080/swagger-ui.html and the OpenAPI spec at http://localhost:8080/v3/api-docs.

Swagger is enabled by default. Set `SWAGGER_ENABLED=false` (for example in production) to turn it off; then `/swagger-ui.html` and `/v3/api-docs` return 404.

## Project structure

Base package `com.cashi.feew`:

- `model`: data classes and enums
- `service`: business logic
- `fee`: fee rules, one per transaction type
- `exception`: custom exceptions
- `controller`, `dto`, `config`: REST layer, payload classes and Spring configuration
- `entity`, `repository`: JPA persistence

Database migrations are Liquibase formatted SQL files in `src/main/resources/db/changelog/changes/`.

## Development

### Code style

Kotlin code is checked and formatted with [ktlint](https://pinterest.github.io/ktlint/), configured in `.editorconfig`.

- Format all code: `./mvnw ktlint:format`
- Check only: `./mvnw ktlint:check` (also runs as part of `./mvnw verify`)
- Format automatically on every commit: run this once after cloning

```bash
git config core.hooksPath .githooks
```

The hook in `.githooks/pre-commit` formats the staged Kotlin files and adds them back to the commit.
