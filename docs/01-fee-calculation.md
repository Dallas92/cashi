# 01 Fee calculation

**Branch:** `feature/fee-calculation`

## User story

As a **finance operator**, I want the fee for a transaction to be calculated from its type and amount, so that every customer is charged the correct, predictable fee.

## Acceptance criteria

- Given a Mobile Top Up transaction of 1000 USD, when the fee is calculated, then the fee is 1.5, the rate is 0.0015 and the description is "Standard fee rate of 0.15%".
- Given an amount whose fee has more decimals than the asset allows, when the fee is calculated, then it is rounded half up to 2 decimals for FIAT and 8 decimals for CRYPTO, with no floating-point error.
- Given a transaction type with no fee rule, when the fee is calculated, then it is rejected with a clear "unsupported transaction type" error.
- Given an amount of zero or less, when the fee is calculated, then it is rejected.

## Notes

- Pure Kotlin, no Spring or Restate dependency, so it is fast to unit test.
- Amounts and rates use `BigDecimal`.
- Each transaction type has its own fee rule, so adding a type (feature 08) means adding one rule.
- Only `type` and `amount` decide the rate and fee. `asset_type` only decides the rounding scale. `asset` and `transaction_id` do not affect the fee.
- Code layout under `com.cashi.feew`: `model` (data classes and enums), `service` (`FeeCalculatorService`, which picks the `FeeRule` for the transaction type), `fee` (the `FeeRule` interface and its implementations, starting with `MobileTopUpFeeRule`) and `exception`. Each class has its own file.
- The description is generated from the rate, so it stays correct if the rate changes.
- The fee keeps the asset's scale (for example `1.50`). The JSON format is decided in feature 02.
