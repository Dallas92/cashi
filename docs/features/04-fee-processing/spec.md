# 04 Fee processing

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
