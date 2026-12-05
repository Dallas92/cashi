# 05 Fee workflow

**Branch:** `feature/fee-workflow`

## User story

As a **finance operator**, I want fee processing to run as a durable workflow that calculates, charges and records the fee, so that a crash or retry never loses a fee or charges it twice.

## Acceptance criteria

- Given a valid transaction, when the workflow runs, then it calculates the fee, charges it, records the result, and returns the final state.
- Given the application crashes after the fee was charged, when it restarts, then the workflow resumes and does not charge again.
- Given the same `transaction_id` is submitted twice, when the workflow runs, then the fee is charged and recorded once, and the second call returns the same result.
- Given the charge step fails temporarily, when Restate retries, then the workflow completes without manual action.
- Given an unsupported transaction type, when the workflow starts, then it fails without charging anything.

## Notes

- Steps are durable Restate actions, so each completed step is not repeated.
- The charge step is simulated (see the assumptions in the docs index).
- The workflow key is the `transaction_id`.
- The only state is `SETTLED - PENDING FEE`, the one the challenge shows; the workflow returns it after the fee is recorded.
- Steps, each a Restate `runBlock` recorded in the journal: `find-existing` (return the stored result if the transaction was already recorded), `calculate` (validation errors become terminal 400 errors, so nothing is charged and Restate does not retry), `charge` (simulated, returns `charge_<transaction_id>`), `record` (stores the row; recording an existing `transaction_id` keeps the first row).
- Calling `run` again for a key that already ran returns 409 from Restate. Callers get the stored result with `attach` (`/restate/workflow/FeeWorkflow/<key>/attach`). Feature 06 does this.
- Restate keeps a finished workflow for only 24 hours by default. So the first step, `find-existing`, looks the `transaction_id` up in the database and returns the stored result when a row exists; the fee is never charged again, even after Restate has forgotten the workflow.
- A repeat of a processed `transaction_id` returns the stored result, whatever the new payload. The API compares it with the request and answers 409 when the details differ (feature 02), so a conflicting request charges nothing.
- An amount above 1,000,000,000 fails `calculate` as a terminal error: a value too large for the `NUMERIC(19,2)` column would otherwise fail in `record` and be retried forever.
- `created_at` is set when the row is recorded (current UTC time from the injected clock), not when the fee is calculated.
- Workflow input and output are `@Serializable` classes in the `restate` package; `BigDecimal` and `Instant` travel as strings.
