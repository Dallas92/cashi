# 01 Fee calculation: plan

How the story in [spec.md](spec.md) is built. The spec says what and why; this says how.

## Design

- Plain Kotlin logic with no Restate dependency, so it is fast to unit test: the tests build `FeeCalculatorService` directly, without a Spring context.
- Amounts and rates use `BigDecimal`.
- Only `type` and `amount` decide the rate and fee. `asset_type` only decides the rounding scale. `asset` and `transaction_id` do not affect the fee.
- Code layout under `com.cashi.feew`: `model` (data classes and enums), `service` (`FeeCalculatorService`, which picks the `FeeRule` for the transaction type), `fee` (the `FeeRule` interface and its implementations, one per transaction type) and `exception`. Each class has its own file.
- The description is generated from the rate, so it stays correct if the rate changes.
- The fee keeps the asset's scale (for example `1.50`). The JSON format is decided in feature 02.
- `FeeCalculatorService.validate` holds the checks (positive amount, at most 1,000,000,000, at most two decimals, asset matches asset type, a rule exists) so the controller can run them before starting the workflow; `calculate` runs them and then applies the rule. It returns the fee, rate and description; the creation time is set when the row is recorded (feature 03).
