# Architecture

How the system is put together, what it is built from, and which parts exist today. Details of each part follow the feature docs in [docs/features/](README.md).

## Components

```mermaid
flowchart LR
    client([API client / Swagger UI])

    subgraph app[Spring Boot application]
        direction TB
        api[FeeController<br/>implements FeeApi]
        calc[FeeCalculatorService<br/>+ FeeRule per transaction type]
        rec[FeeTransactionService]
        wf[Fee workflow]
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

| Component | Role | State |
|-----------|------|-------|
| `FeeApi` / `FeeController` | REST endpoint `POST /transaction/fee`, request validation, Swagger documentation | Built |
| `SecurityConfig` / `JsonAuthenticationEntryPoint` | Basic authentication for the API (one user from `application.yaml`, set through `API_USERNAME` and `API_PASSWORD`); 401 with an `UNAUTHORIZED` error body. Swagger, the OpenAPI spec and `/actuator/health` stay open | Built |
| `TraceIdHeaderFilter` | Returns the trace ID of each request in the `X-Trace-Id` response header | Built |
| `GlobalExceptionHandler` | Turns validation errors and malformed requests into 400 responses, a reused `transaction_id` with different details into 409, and workflow problems into 503 (unavailable or timed out) or 500 (failed) | Built |
| `RestateFeeWorkflowService` | Starts the workflow for a `transaction_id` and waits for its result through the Restate client | Built (feature 04) |
| `FeeCalculatorService` | Validates the transaction (positive and at most 1,000,000,000, two decimals, asset matches asset type, a rule exists), picks the `FeeRule` for its type, returns the fee, rate and description | Built |
| `FeeRule` implementations | One rule per transaction type: `MobileTopUpFeeRule` 0.15%, `BillPaymentFeeRule` 0.25%, `InternationalTransferFeeRule` 1.5% | Built |
| `FeeTransactionService` | Finds a stored result, or stores a calculation with `created_at` set to the current UTC time (an existing row for the same `transaction_id` is kept) | Built, called by the workflow |
| PostgreSQL + Liquibase | Stores results in the `feew` schema; the schema is created by migrations | Built |
| Restate server | Runs durable workflows (retries, no lost or duplicated steps); runs in Docker Compose and the app registers with it at startup | Built |
| Fee workflow | Calculate, charge (simulated), record, keyed by `transaction_id` | Built (feature 04) |

## Request flow

The endpoint validates the request, then hands the transaction to a Restate workflow. Each step is durable, so a crash or a retry does not charge twice.

```mermaid
sequenceDiagram
    actor C as Client
    participant A as FeeController
    participant R as Restate
    participant W as Fee workflow
    participant S as FeeCalculatorService
    participant T as FeeTransactionService
    participant D as PostgreSQL
    C->>A: POST /transaction/fee
    A->>A: validate request (400 on error)
    A->>R: start workflow (key = transaction_id)
    R->>W: run
    W->>T: step 1: find an existing result
    T->>D: look up transaction_id (stop here if found)
    W->>S: step 2: calculate fee
    W->>W: step 3: charge fee (simulated)
    W->>T: step 4: record result
    T->>D: insert with created_at = now (UTC)
    W-->>R: result
    R-->>A: result
    A-->>C: 200 with the fee and state
```

Submitting the same `transaction_id` again starts nothing new: Restate reports the workflow as already accepted, the endpoint waits for its result and returns the same response. If Restate has already forgotten the workflow (it keeps finished ones for 24 hours by default), step 1 finds the stored row and the workflow returns it without charging. If Restate cannot be reached or does not answer within `fee.workflow.timeout`, the endpoint returns 503.

## Data model

```mermaid
erDiagram
    FEE_TRANSACTIONS {
        varchar transaction_id PK
        numeric amount
        varchar asset
        varchar asset_type
        varchar type
        numeric fee
        numeric rate
        varchar state
        varchar description
        timestamptz created_at
    }
```

Amounts and fees are `NUMERIC` with 2 decimals, and the enums are stored by name. The table is `feew.fee_transactions`.

## Code layout

```mermaid
flowchart TB
    controller[controller<br/>FeeApi, FeeController, GlobalExceptionHandler]
    dto[dto<br/>FeeRequest, FeeResponse, ErrorResponse]
    service[service<br/>FeeCalculatorService, FeeChargeService, FeeTransactionService, RestateFeeWorkflowService]
    restate[restate<br/>FeeWorkflow, RestateRegistrar, workflow classes]
    config[config<br/>SecurityConfig, OpenApiConfig, ClockConfig, TraceIdHeaderFilter]
    fee[fee<br/>FeeRule, PercentageFeeRule, one rule per type]
    model[model<br/>Asset, AssetType, TransactionType, TransactionState, FeeTransaction, FeeCalculation]
    repository[repository<br/>FeeTransactionRepository]
    entity[entity<br/>FeeTransactionEntity]
    exception[exception]

    controller --> dto
    controller --> service
    service --> restate
    restate --> service
    controller --> config
    service --> fee
    service --> repository
    repository --> entity
    dto --> model
    service --> model
    fee --> model
    service --> exception
```

## Technology

| Area | Choice |
|------|--------|
| Language and framework | Kotlin, Spring Boot 4, Java 21 |
| Build | Maven (wrapper) |
| Database | PostgreSQL 17 in Docker Compose; Liquibase migrations; Spring Data JPA |
| Logging and tracing | Micrometer Tracing (Brave); trace ID and span ID in every log line |
| Workflow engine | Restate 1.8 server in Docker Compose; Restate Kotlin SDK |
| API documentation | springdoc-openapi (Swagger UI at `/swagger-ui.html`) |
| Security | Spring Security, basic authentication |
| Tests | JUnit 5, `@WebMvcTest`, `@DataJpaTest` on in-memory H2, Cucumber (BDD) |
| Code style | ktlint with a pre-commit hook |
