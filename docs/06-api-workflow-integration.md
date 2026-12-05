# 06 API and workflow integration

**Branch:** `feature/api-workflow-integration`

## User story

As an **API client**, I want `POST /transaction/fee` to run the fee workflow and return its result, so that one request gives me the calculated and recorded fee.

## Acceptance criteria

- Given the sample request from the challenge (`txn_001`, 1000 USD, Mobile Top Up), when it is posted, then the response matches the expected payload: fee 1.5, rate 0.0015, state `SETTLED - PENDING FEE`, description "Standard fee rate of 0.15%".
- Given the response was returned, when I look in the database, then the same result is stored.
- Given the same request is posted twice, when I compare the responses, then they are identical and only one record exists.
- Given a `transaction_id` that was already processed, when it is posted again with different details, then the response is 409 and nothing is charged or changed; the same details return the stored result.
- Given Restate is unavailable, when a request is posted, then the response is a clear 5xx error, not a hang.

## Notes

- The controller calls the workflow through the Restate client and maps its result to the response model from feature 02.
- The controller still validates first (fail fast, no Restate call for bad requests). Then it submits the workflow with `send` and waits on the workflow handle with `attach`, so a first request and a repeat both return the stored result.
- Restate unreachable, or no answer within `fee.workflow.timeout` (10s by default): 503 `WORKFLOW_UNAVAILABLE`. A failed workflow: 500 `WORKFLOW_FAILED`.
- The controller compares the returned result with the request (amounts compared by value, so `1000` and `1000.00` match) and answers 409 `TRANSACTION_CONFLICT` when the details differ.
- A repeat for a key that already ran is the same path: `send` reports it as already accepted and `attach` returns the existing result.
