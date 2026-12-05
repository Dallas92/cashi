# 03 Persistence

**Branch:** `feature/persistence`

## User story

As a **finance operator**, I want the result of every fee calculation and charge to be stored, so that I can audit what was charged and when.

## Acceptance criteria

- Given a completed fee calculation, when it is saved, then the transaction id, amount, asset, asset type, type, fee, rate, state, description and creation time are stored in the `feew` schema.
- Given a transaction id that already exists, when it is saved again, then no duplicate row is created and the stored row is returned unchanged.
- Given the application starts on an empty database, when Liquibase runs, then the table is created automatically.
- Given a stored transaction, when it is read back, then the values equal what was saved, including decimal precision.

## Notes

- Table `feew.fee_transactions`, created by migration `002-create-fee-transactions-table.sql`. `transaction_id` is the primary key.
- `amount` and `fee` are `NUMERIC(19,2)`, `rate` is `NUMERIC(10,6)`, `created_at` is `TIMESTAMP WITH TIME ZONE`. No floating point.
- Enums (`asset`, `asset_type`, `type`, `state`) are stored by their names such as `USD` and `MOBILE_TOP_UP`, not by display name, so renaming a label does not break old rows.
- Code: `FeeTransactionEntity` in `entity`, `FeeTransactionRepository` in `repository`, and `FeeTransactionService` in `service` (`record(...)` to store, `find(...)` to read a stored row).
- `created_at` is the time the row is recorded: `record` takes the current UTC time from the injected `Clock`, it is not part of the fee calculation.
- `record` looks the id up first and returns the existing row if there is one. Two truly simultaneous inserts of the same id are stopped by the primary key; the workflow in feature 05 serializes calls per `transaction_id`, so that case does not occur there.
- The fee workflow (feature 05) records every processed transaction through this service, and looks the id up with `find` before charging, so a stored transaction is never charged again.
- The tests use `@DataJpaTest` against an in-memory H2 database in PostgreSQL mode (profile `test`, `src/test/resources/application-test.yaml`), so they need no running database. Each test is rolled back. H2 is not Postgres, so a new migration should also be tried against the compose Postgres by starting the app; migration 002 was.
