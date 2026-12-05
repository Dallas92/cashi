# Testing

How the project is tested, what each layer covers, and what is only checked by hand. Run everything with:

```bash
./mvnw test
```

No database, Restate or Docker is needed.

## Layers

| Layer | Tools | What it covers |
|-------|-------|----------------|
| Unit tests | JUnit 5, parameterized tests | Fee calculation and validation rules, the charge service, workflow input and output serialization, request comparison |
| Controller tests | `@WebMvcTest`, MockMvc | Request validation, error responses and codes, authentication, the 409 conflict, Swagger documentation, with a fake workflow |
| Database tests | `@DataJpaTest` on in-memory H2 (PostgreSQL mode) | Storing and reading fee transactions, no duplicates for one `transaction_id` |
| Application tests | `@SpringBootTest` | The application starts, Restate serves the workflow manifest, trace and span IDs reach the logs, the trace ID header, the Swagger switch |
| BDD scenarios | Cucumber, Gherkin | The behaviour in readable Given / When / Then form (below) |

## BDD scenarios

The features are in `src/test/resources/features`: fee calculation, the sample request and response, request validation, authentication, idempotency (including conflicts) and transaction types. They can be read without knowing Kotlin. The steps and Spring setup are in `src/test/kotlin/com/cashi/feew/bdd`, and `CucumberTest` is the JUnit runner, so `./mvnw test` runs them with everything else. Add a scenario for every new behaviour.

The scenarios call the real controller, security, validation, services and repository, with a fixed clock so the sample response matches the requirements to the microsecond.

## Stand-ins and what they hide

- **H2 instead of Postgres.** The tests use an in-memory H2 database in PostgreSQL mode (profile `test`, `src/test/resources/application-test.yaml`), so they run anywhere. H2 is not Postgres, so a new migration should also be tried by starting the app against the Compose Postgres.
- **A fake workflow in controller tests, an in-process workflow in the BDD scenarios.** `FakeFeeWorkflowService` and `InProcessFeeWorkflowService` stand in for Restate. The in-process one runs the same lookup, calculate, charge and record services once per `transaction_id`, so the scenarios check what the system does, but not Restate's own durability.

## Only checked by hand

- The real round trip through Restate: start the stack as described in the README, send a request, and repeat it.
- Resuming after a crash and retrying a failed charge. Both rely on Restate's journal; neither has an automated test.
- A repeat after Restate has forgotten the workflow: restart the Restate container (its data is in memory) and post the same transaction again. The response is identical and nothing is charged twice.
