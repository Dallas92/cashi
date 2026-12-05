# 05 Fee processing

**Branches:** `feature/fee-workflow`, `feature/api-workflow-integration`

## User stories

As a **finance operator**, I want fee processing to run as a durable workflow that calculates, charges and records the fee, so that a crash or retry never loses a fee or charges it twice.

As an **API client**, I want `POST /transaction/fee` to run the fee workflow and return its result, so that one request gives me the calculated and recorded fee.

## Acceptance criteria

The workflow:

- Given a valid transaction, when the workflow runs, then it calculates the fee, charges it, records the result, and returns the final state.
- Given the application crashes after the fee was charged, when it restarts, then the workflow resumes and does not charge again.
- Given the same `transaction_id` is submitted twice, when the workflow runs, then the fee is charged and recorded once, and the second call returns the same result.
- Given the charge step fails temporarily, when Restate retries, then the workflow completes without manual action.
- Given an unsupported transaction type, when the workflow starts, then it fails without charging anything.

The API:

- Given the sample request from the requirements (`txn_001`, 1000 USD, Mobile Top Up), when it is posted, then the response matches the expected payload: fee 1.5, rate 0.0015, state `SETTLED - PENDING FEE`, description "Standard fee rate of 0.15%".
- Given the response was returned, when I look in the database, then the same result is stored.
- Given the same request is posted twice, when I compare the responses, then they are identical and only one record exists.
- Given a `transaction_id` that was already processed, when it is posted again with different details, then the response is 409 and nothing is charged or changed; the same details return the stored result.
- Given Restate is unavailable, when a request is posted, then the response is a clear 5xx error, not a hang.

## Workflow notes

- Steps are durable Restate actions, so each completed step is not repeated. The workflow key is the `transaction_id`.
- The charge step is simulated (see the assumptions in the docs index).
- The only state is `SETTLED - PENDING FEE`, the one the requirements show; the workflow returns it after the fee is recorded.
- Steps, each a Restate `runBlock` recorded in the journal: `find-existing` (return the stored result if the transaction was already recorded), `calculate` (validation errors become terminal 400 errors, so nothing is charged and Restate does not retry), `charge` (simulated, returns `charge_<transaction_id>`), `record` (stores the row; recording an existing `transaction_id` keeps the first row).
- Calling `run` again for a key that already ran returns 409 from Restate. Callers get the stored result with `attach` (`/restate/workflow/FeeWorkflow/<key>/attach`); the API does this.
- Restate keeps a finished workflow for only 24 hours by default. So the first step, `find-existing`, looks the `transaction_id` up in the database and returns the stored result when a row exists; the fee is never charged again, even after Restate has forgotten the workflow.
- An amount above 1,000,000,000 fails `calculate` as a terminal error: a value too large for the `NUMERIC(19,2)` column would otherwise fail in `record` and be retried forever.
- `created_at` is set when the row is recorded (current UTC time from the injected clock), not when the fee is calculated.
- Workflow input and output are `@Serializable` classes in the `restate` package; `BigDecimal` and `Instant` travel as strings.

## API notes

- The controller validates first (fail fast, no Restate call for bad requests). Then it submits the workflow with `send` and waits on the workflow handle with `attach`, so a first request and a repeat both return the stored result; a repeat for a key that already ran takes the same path.
- The controller compares the returned result with the request (amounts compared by value, so `1000` and `1000.00` match). A different amount, asset, asset type or type under the same `transaction_id` is a 409 `TRANSACTION_CONFLICT` (feature 02), so a conflicting request charges nothing.
- Restate unreachable, or no answer within `fee.workflow.timeout` (10s by default): 503 `WORKFLOW_UNAVAILABLE`. A failed workflow: 500 `WORKFLOW_FAILED`.
- The controller maps the workflow result to the response model from feature 02.
