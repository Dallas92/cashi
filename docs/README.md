# Documentation

- [requirements.md](requirements.md): the original requirements
- [architecture.md](architecture.md): components, request flow, data model and code layout
- [features/](#features): one user story per feature, with acceptance criteria
- [testing.md](testing.md): the test layers, what the stand-ins hide and what is only checked by hand
- [limitations.md](limitations.md): what the service does not do yet and what to change before real use

## Features

Each feature is written as a business user story with acceptance criteria, in the order they were built. One feature is one `feature/<name>` branch and one pull request. All five features are built; the stories were updated afterwards where later work changed them (for example 409 conflicts, the amount limit and the stored-result lookup).

| # | Feature | Branch | Depends on |
|---|---------|--------|------------|
| 01 | [Fee calculation](features/01-fee-calculation.md) | `feature/fee-calculation`, `feature/more-transaction-types` | none |
| 02 | [API contract](features/02-api-contract.md) | `feature/api-contract` | none |
| 03 | [Persistence](features/03-persistence.md) | `feature/persistence` | 02 |
| 04 | [Restate setup](features/04-restate-setup.md) | `feature/restate-setup` | none |
| 05 | [Fee processing](features/05-fee-processing.md) | `feature/fee-workflow`, `feature/api-workflow-integration` | 01, 02, 03, 04 |

## Assumptions

- The "charge" step is simulated. There is no real payment system in the challenge.
- Mobile Top Up is the only transaction type with a fee defined in the challenge: 0.15%.
- Only the state `SETTLED - PENDING FEE` appears in the challenge. The workflow uses only that state.
- Bill Payment (0.25%) and International Transfer (1.5%) are our own proposal.
- The maximum amount (1,000,000,000) is our own choice; the database column allows more, but an unbounded value would fail late.
- A reused `transaction_id` with different details is a 409 conflict, not a silent return of the first result.
- The API uses one shared basic-authentication user taken from configuration, not per-client credentials.

## Story format

Each story reads "As a ..., I want ..., so that ...". Acceptance criteria use Given / When / Then, so they became the Cucumber scenarios described in [testing.md](testing.md).
