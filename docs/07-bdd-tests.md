# 07 BDD tests

**Branch:** `feature/bdd-tests`

## User story

As a **reviewer**, I want the behaviour described as readable scenarios that run as tests, so that I can see what the system does and trust that it still does it.

## Acceptance criteria

- Given the feature files, when `./mvnw test` runs, then every scenario executes and passes.
- Scenarios cover fee calculation, API validation, idempotency and the full sample request from the challenge.
- Given a developer reads a `.feature` file, when they have no code knowledge, then they can still understand the business rule.
- Integration scenarios run against a real Postgres (and Restate if practical), not mocks.

## Notes

- Uses Cucumber with Gherkin features. Scenarios reuse the Given / When / Then criteria from the other docs.
- Unit tests for each feature are written in that feature's own branch. This feature adds the BDD layer on top.
