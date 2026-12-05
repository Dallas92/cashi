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

- The types and rates are our own proposal, since the challenge defines only Mobile Top Up:

  | Type | Rate | Description in the response | Rule |
  |------|------|-----------------------------|------|
  | Mobile Top Up | 0.15% | Standard fee rate of 0.15% | `MobileTopUpFeeRule` |
  | Bill Payment | 0.25% | Standard fee rate of 0.25% | `BillPaymentFeeRule` |
  | International Transfer | 1.5% | Premium fee rate of 1.5% | `InternationalTransferFeeRule` |

- Adding a type: a new `TransactionType` value (its `displayName` is the value clients send), one `PercentageFeeRule` subclass, and tests. The new type shows up in Swagger and in the request validation by itself, and the workflow and controller are untouched.
- All types use the same two-decimal, half-up rounding and the same amount and asset checks.
- Optional in the challenge. Done only after the full flow works.
