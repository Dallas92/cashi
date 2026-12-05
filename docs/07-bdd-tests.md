# 07 BDD tests

**Branch:** `feature/bdd-tests`

## User story

As a **reviewer**, I want the behaviour described as readable scenarios that run as tests, so that I can see what the system does and trust that it still does it.

## Acceptance criteria

- Given the feature files, when `./mvnw test` runs, then every scenario executes and passes.
- Scenarios cover fee calculation, API validation, authentication, idempotency (including conflicts), transaction types and the full sample request from the challenge.
- Given a developer reads a `.feature` file, when they have no code knowledge, then they can still understand the business rule.
- Integration scenarios run through the real controller, security, services and database layer. Postgres is replaced by in-memory H2 and Restate by an in-process stand-in (see the notes), because a real stack would make `./mvnw test` depend on Docker.

## Notes

- Uses Cucumber with Gherkin features. Scenarios reuse the Given / When / Then criteria from the other docs.
- Features are in `src/test/resources/features` (fee calculation, the challenge sample, request validation, authentication, idempotency, transaction types); the Kotlin steps and Spring setup are in `src/test/kotlin/com/cashi/feew/bdd`. `CucumberTest` is the JUnit runner, so `./mvnw test` runs them with everything else.
- The scenarios call the real controller, security, validation, services and repository (in-memory H2, like the other database tests), with a fixed clock so the sample response matches the challenge to the microsecond.
- They do not start Restate: `InProcessFeeWorkflowService` stands in for the workflow and runs the same lookup, calculate, charge and record services once per `transaction_id`. So they check what the system does, but not Restate's own durability. That round trip is still only checked by hand against Docker Compose, and Postgres is replaced by H2.
- Unit tests for each feature are written in that feature's own branch. This feature adds the BDD layer on top.
