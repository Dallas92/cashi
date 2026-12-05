# 03 Persistence

**Branch:** `feature/persistence`

## User story

As a **finance operator**, I want the result of every fee calculation and charge to be stored, so that I can audit what was charged and when.

## Acceptance criteria

- Given a completed fee calculation, when it is saved, then the transaction id, amount, asset, asset type, type, fee, rate, state, description and creation time are stored in the `feew` schema.
- Given a transaction id that already exists, when it is saved again, then no duplicate row is created and the stored row is returned unchanged.
- Given the application starts on an empty database, when Liquibase runs, then the table is created automatically.
- Given a stored transaction, when it is read back, then the values equal what was saved, including decimal precision.
