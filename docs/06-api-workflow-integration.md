# 06 API and workflow integration

**Branch:** `feature/api-workflow-integration`

## User story

As an **API client**, I want `POST /transaction/fee` to run the fee workflow and return its result, so that one request gives me the calculated and recorded fee.

## Acceptance criteria

- Given the sample request from the challenge (`txn_001`, 1000 USD, Mobile Top Up), when it is posted, then the response matches the expected payload: fee 1.5, rate 0.0015, state `SETTLED - PENDING FEE`, description "Standard fee rate of 0.15%".
- Given the response was returned, when I look in the database, then the same result is stored.
- Given the same request is posted twice, when I compare the responses, then they are identical and only one record exists.
- Given Restate is unavailable, when a request is posted, then the response is a clear 5xx error, not a hang.

## Notes

- The controller calls the workflow through the Restate client and maps its result to the response model from feature 02.
- If `run` answers 409 (the key already ran), the controller attaches to the existing workflow and returns its result.
