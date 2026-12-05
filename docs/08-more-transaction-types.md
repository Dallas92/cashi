# 08 More transaction types

**Branch:** `feature/more-transaction-types`

## User story

As a **product owner**, I want to support more transaction types with their own fees, so that the service can charge the right fee for every kind of transaction we handle.

## Acceptance criteria

- Given a new transaction type with a fee rule, when a transaction of that type is submitted, then the fee uses that type's rate and description.
- Given the existing Mobile Top Up type, when new types are added, then its behaviour is unchanged.
- Given a type with no rule, when it is submitted, then it is still rejected.
- Adding a new type needs one new fee rule and its tests, with no change to the workflow or controller.

## Notes

- The types and rates are our own proposal, since the challenge defines only Mobile Top Up. They will be listed here once chosen.
- Optional in the challenge. Done only after the full flow works.
