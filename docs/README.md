# Feature documentation

Each feature is written as a business user story with acceptance criteria, in the order we plan to build them. One feature is one `feature/<name>` branch and one pull request.

| # | Feature | Branch | Depends on |
|---|---------|--------|------------|
| 01 | [Fee calculation](01-fee-calculation.md) | `feature/fee-calculation` | none |
| 02 | [API contract](02-api-contract.md) | `feature/api-contract` | none |
| 03 | [Persistence](03-persistence.md) | `feature/persistence` | 02 |
| 04 | [Restate setup](04-restate-setup.md) | `feature/restate-setup` | none |
| 05 | [Fee workflow](05-fee-workflow.md) | `feature/fee-workflow` | 01, 03, 04 |
| 06 | [API and workflow integration](06-api-workflow-integration.md) | `feature/api-workflow-integration` | 02, 05 |
| 07 | [BDD tests](07-bdd-tests.md) | `feature/bdd-tests` | 06 |
| 08 | [More transaction types](08-more-transaction-types.md) | `feature/more-transaction-types` | 06 |
| 09 | [README and architecture docs](09-readme-docs.md) | `feature/readme-docs` | all |

The original challenge text is in [challenge-requirements.md](challenge-requirements.md). How the system fits together is in [architecture.md](architecture.md).

## Assumptions

- The "charge" step is simulated. There is no real payment system in the challenge.
- Mobile Top Up is the only transaction type with a fee defined in the challenge: 0.15%.
- Only the state `SETTLED - PENDING FEE` appears in the challenge. The workflow uses only that state.
- Bill Payment (0.25%) and International Transfer (1.5%) are our own proposal.

## Story format

Each story reads "As a ..., I want ..., so that ...". Acceptance criteria use Given / When / Then, so they can become Cucumber scenarios in feature 07.
