# 01 Fee calculation

**Branches:** `feature/fee-calculation`, `feature/more-transaction-types`

## User stories

As a **finance operator**, I want the fee for a transaction to be calculated from its type and amount, so that every customer is charged the correct, predictable fee.

As a **product owner**, I want to support more transaction types with their own fees, so that the service can charge the right fee for every kind of transaction we handle.

## Acceptance criteria

- Given a Mobile Top Up transaction of 1000 USD, when the fee is calculated, then the fee is 1.5, the rate is 0.0015 and the description is "Standard fee rate of 0.15%".
- Given an amount whose fee has more decimals than the asset allows, when the fee is calculated, then it is rounded half up to 2 decimals for both FIAT and CRYPTO, with no floating-point error.
- Given a transaction type with no fee rule, when the fee is calculated, then it is rejected with a clear "unsupported transaction type" error.
- Given an amount of zero or less, or above 1,000,000,000, when the fee is calculated, then it is rejected.
- Given a Bill Payment or an International Transfer, when the fee is calculated, then the fee uses that type's rate and description.
- Given the existing Mobile Top Up type, when new types are added, then its behaviour is unchanged.
- Adding a new type needs one new fee rule and its tests, with no change to the workflow or controller.

## Transaction types

Only Mobile Top Up comes from the requirements; the other two types and their rates are our own proposal.

| Type | Rate | Description in the response | Rule |
|------|------|-----------------------------|------|
| Mobile Top Up | 0.15% | Standard fee rate of 0.15% | `MobileTopUpFeeRule` |
| Bill Payment | 0.25% | Standard fee rate of 0.25% | `BillPaymentFeeRule` |
| International Transfer | 1.5% | Premium fee rate of 1.5% | `InternationalTransferFeeRule` |

To add a type: a new `TransactionType` value (its `displayName` is the value clients send), one `PercentageFeeRule` subclass, and tests. The new type shows up in Swagger and in the request validation by itself, and the workflow and controller are untouched. All types use the same two-decimal, half-up rounding and the same amount and asset checks.

## Notes

- Plain Kotlin logic with no Restate dependency, so it is fast to unit test: the tests build `FeeCalculatorService` directly, without a Spring context.
- Amounts and rates use `BigDecimal`.
- Only `type` and `amount` decide the rate and fee. `asset_type` only decides the rounding scale. `asset` and `transaction_id` do not affect the fee.
- Code layout under `com.cashi.feew`: `model` (data classes and enums), `service` (`FeeCalculatorService`, which picks the `FeeRule` for the transaction type), `fee` (the `FeeRule` interface and its implementations, one per transaction type) and `exception`. Each class has its own file.
- The description is generated from the rate, so it stays correct if the rate changes.
- The fee keeps the asset's scale (for example `1.50`). The JSON format is decided in feature 02.
- `FeeCalculatorService.validate` holds the checks (positive amount, at most 1,000,000,000, at most two decimals, asset matches asset type, a rule exists) so the controller can run them before starting the workflow; `calculate` runs them and then applies the rule. It returns the fee, rate and description; the creation time is set when the row is recorded (feature 03).
