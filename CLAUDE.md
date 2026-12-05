# Project context

Cashi technology challenge: a REST API (`POST /transaction/fee`) that calculates, charges and records transaction fees through a Restate workflow. Full requirements are in [docs/requirements.md](docs/requirements.md). The implemented features are documented as business user stories in [docs/features/](docs/README.md) (only business requirements belong there, not developer setup); keep them up to date when a feature changes.

## Stack

- Kotlin, Spring Boot 4, Java 21, Maven (use the wrapper: `./mvnw`)
- Auth: Spring Security basic authentication, one user from `application.yaml` (`spring.security.user`, placeholders `API_USERNAME` and `API_PASSWORD` with defaults `fee-client` and `fee-secret`), `SecurityConfig` leaves Swagger, the OpenAPI spec and `/actuator/health` open and answers 401 with `JsonAuthenticationEntryPoint`; `@WebMvcTest` tests import `SecurityConfig` and `JsonAuthenticationEntryPoint` and send `httpBasic("fee-client", "fee-secret")`
- `TraceIdHeaderFilter` returns the trace ID in the `X-Trace-Id` response header
- Swagger is on by default; `SWAGGER_ENABLED=false` switches it off
- Logging: Micrometer Tracing with Brave puts `[traceId,spanId]` in every log line (`logging.pattern.correlation`); log with SLF4J (`LoggerFactory.getLogger(javaClass)`)
- Postgres via Docker Compose, Liquibase migrations, Spring Data JPA
- `POST /transaction/fee` validates through `FeeCalculatorService.validate`, then calls the `FeeWorkflowService` interface (`RestateFeeWorkflowService`: submit, then attach to the workflow handle, with `fee.workflow.timeout`); tests use `FakeFeeWorkflowService`. The client reads `restate.client.base-uri` (ingress, port 8081, not the app's 8080)
- Restate for workflow execution: server in Docker Compose (service `restate`: ingress 8081, admin 9070), Kotlin SDK Spring starter; the app serves its services on port 9080 (`restate.sdk.http.port`) and `RestateRegistrar` registers it at startup (`restate.registration.*`, disabled in the `test` profile); the ports and addresses are placeholders in `application.yaml` (`RESTATE_SDK_PORT`, `RESTATE_ADMIN_URL`, `RESTATE_SERVICE_URI`, `RESTATE_INGRESS_URL`). Handlers use the reflection style: the first parameter is the request body, there is no `ctx` parameter. The SDK needs Jackson 2 `databind`, added to `pom.xml`. Workflow inputs and step results are `@Serializable` (kotlinx.serialization plugin in `pom.xml`), with `BigDecimalSerializer` and `InstantSerializer`; durable steps use `runBlock` and domain errors become `TerminalException`

## Run and test

- Start the database and Restate: `docker compose up -d` (stop with `docker compose down`)
- Run the app: `./mvnw spring-boot:run`
- Tests: `./mvnw test` (no database needed: tests use in-memory H2 in PostgreSQL mode through the `test` profile)
- Format code: `./mvnw ktlint:format`; check: `./mvnw ktlint:check` (ktlint, rules in `.editorconfig`)
- A pre-commit hook in `.githooks/` formats staged Kotlin files; enable it with `git config core.hooksPath .githooks`
- The Docker CLI is not on `PATH` in the agent shell; use `/Applications/Docker.app/Contents/Resources/bin/docker`

## Database

- Compose service and container: `db` (Postgres 17), database `cashi`, schema `feew`
- Default credentials: user `user`, password `password`
- Data lives in tmpfs, so it is wiped whenever the container stops
- Hibernate does not manage the schema (`ddl-auto: validate`); Liquibase does

## Migrations

- Liquibase formatted SQL in `src/main/resources/db/changelog/changes/`
- Name files `00N-description.sql` and list them in `db/changelog/db.changelog-master.yaml`
- Each file starts with `--liquibase formatted sql`, then `--changeset daulet.bulegenov:00N-description`
- No rollback lines
- Don't create tables before they are needed
- Database tests use `@DataJpaTest` (or `@SpringBootTest`) with `@ActiveProfiles("test")` and `@AutoConfigureTestDatabase(replace = NONE)`, which points them at in-memory H2 (`src/test/resources/application-test.yaml`); they roll back, and tests that really commit must clean up after themselves
- H2 is not Postgres: keep migrations in plain portable SQL, and run the app against the compose Postgres to check a new migration

## Code layout

- Base package `com.cashi.feew`
- One class, interface or enum per file
- `model`: data classes and enums
- `service`: business logic, class names end with `Service`
- `exception`: custom exceptions
- `controller`: REST controllers, the global exception handler, and one `...Api` interface per controller that holds the mappings and Swagger annotations
- `dto`: request, response and error payload classes; snake_case JSON names come from `@JsonNaming` on the DTOs; enums with display names use `@JsonValue` and are matched strictly (unknown value is a 400)
- `config`: Spring configuration classes
- `entity`: JPA entities, one per table
- `repository`: Spring Data repositories
- `fee`: the `FeeRule` interface and its implementations; each transaction type gets its own rule file
- `restate`: the `FeeWorkflow`, its `@Serializable` input and output classes and serializers, and `RestateRegistrar`
- BDD: Cucumber features in `src/test/resources/features`, steps and Spring setup in `src/test/kotlin/com/cashi/feew/bdd` (runner `CucumberTest`, H2, fixed clock, `InProcessFeeWorkflowService` instead of Restate); add a scenario for every new behaviour
- Tests mirror the main package structure
- Test helpers take `assetType` and `type` explicitly, with no default values

## Spec first

- Change the story (`spec.md` in its `docs/features/<nn>-<name>/` folder) before the code, and describe the design in `plan.md`: a new or changed behaviour starts as a new or changed acceptance criterion
- Every acceptance criterion needs an automated test: a Cucumber scenario for behaviour seen through the API, a unit or `@DataJpaTest` test for the rest; a criterion that only a real Restate can check (a crash and resume, a retry of the charge) is checked by hand against Docker Compose and named as such in the PR

## Conventions

- Credentials in the application and Docker Compose configuration are always placeholders with a default (the test configuration uses plain values), for example `${DB_PASSWORD:password}` (`${DB_PASSWORD:-password}` in `docker-compose.yml`), never bare values
- No unnecessary comments in code or config (the explanatory comments in `pom.xml` are intentional)
- Commit and push only on `feature/...` branches; never push to `main` and never force push
- Merge PRs only when asked, and always squash merge (`gh pr merge --squash`) so each PR is one commit on `main`
- Branch names: `feature/<feature-name>` (for example `feature/fee-calculation`); never work directly on `main`
