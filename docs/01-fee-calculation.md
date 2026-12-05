# 01 Fee calculation

**Branch:** `feature/fee-calculation`

## User story

As a **finance operator**, I want the fee for a transaction to be calculated from its type and amount, so that every customer is charged the correct, predictable fee.

## Acceptance criteria

- Given a Mobile Top Up transaction of 1000 USD, when the fee is calculated, then the fee is 1.5, the rate is 0.0015 and the description is "Standard fee rate of 0.15%".
- Given an amount whose fee has more than two decimals, when the fee is calculated, then it is rounded with a documented rounding mode and no floating-point error is introduced.
- Given a transaction type with no fee rule, when the fee is calculated, then it is rejected with a clear "unsupported transaction type" error.
- Given an amount of zero or less, when the fee is calculated, then it is rejected.

## Notes

- Pure Kotlin, no Spring or Restate dependency, so it is fast to unit test.
- Amounts and rates use `BigDecimal`.
- Each transaction type has its own fee rule, so adding a type (feature 08) means adding one rule.
