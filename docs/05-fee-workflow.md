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
- The states used and their transitions will be documented here once decided. The challenge only shows `SETTLED - PENDING FEE`.
