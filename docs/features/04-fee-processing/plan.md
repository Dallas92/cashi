# 04 Fee processing: plan

How the story in [spec.md](spec.md) is built. The spec says what and why; this says how.

## Workflow

- Steps are durable Restate actions, so each completed step is not repeated. The workflow key is the `transaction_id`.
- The charge step is simulated (see the assumptions in the docs index).
- The only state is `SETTLED - PENDING FEE`, the one the requirements show; the workflow returns it after the fee is recorded.
- Steps, each a Restate `runBlock` recorded in the journal: `find-existing` (return the stored result if the transaction was already recorded), `calculate` (validation errors become terminal 400 errors, so nothing is charged and Restate does not retry), `charge` (simulated, returns `charge_<transaction_id>`), `record` (stores the row; recording an existing `transaction_id` keeps the first row).
- Calling `run` again for a key that already ran returns 409 from Restate. Callers get the stored result with `attach` (`/restate/workflow/FeeWorkflow/<key>/attach`); the API does this.
- Restate keeps a finished workflow for only 24 hours by default. So the first step, `find-existing`, looks the `transaction_id` up in the database and returns the stored result when a row exists; the fee is never charged again, even after Restate has forgotten the workflow.
- An amount above 1,000,000,000 fails `calculate` as a terminal error: a value too large for the `NUMERIC(19,2)` column would otherwise fail in `record` and be retried forever.
- `created_at` is set when the row is recorded (current UTC time from the injected clock), not when the fee is calculated.
- Workflow input and output are `@Serializable` classes in the `restate` package; `BigDecimal` and `Instant` travel as strings.

## API

- The controller validates first (fail fast, no Restate call for bad requests). Then it submits the workflow with `send` and waits on the workflow handle with `attach`, so a first request and a repeat both return the stored result; a repeat for a key that already ran takes the same path.
- The controller compares the returned result with the request (amounts compared by value, so `1000` and `1000.00` match). A different amount, asset, asset type or type under the same `transaction_id` is a 409 `TRANSACTION_CONFLICT` (feature 02), so a conflicting request charges nothing.
- Restate unreachable, or no answer within `fee.workflow.timeout` (10s by default): 503 `WORKFLOW_UNAVAILABLE`. A failed workflow: 500 `WORKFLOW_FAILED`.
- The controller maps the workflow result to the response model from feature 02.
