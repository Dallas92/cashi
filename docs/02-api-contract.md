# 02 API contract

**Branch:** `feature/api-contract`

## User story

As an **API client**, I want a clear `POST /transaction/fee` endpoint with a documented request and response, so that I can submit a transaction and understand the result and any errors.

## Acceptance criteria

- Given a valid request with `transaction_id`, `amount`, `asset`, `asset_type` and `type`, when it is posted, then the response contains `transaction_id`, `amount`, `asset`, `type`, `fee`, `state`, `rate`, `created_at` and `description`.
- Given a request with a missing or blank field, when it is posted, then the response is 400 and names the invalid field.
- Given a negative or zero `amount`, when it is posted, then the response is 400.
- Given an unsupported `type`, when it is posted, then the response is a client error with a clear message.
- Field names use snake_case in JSON. `created_at` is formatted as in the challenge sample, for example `2023-08-30 15:42:17.610059`.

## Notes

- This feature only defines models, validation and error handling. The controller returns a stub until feature 06.
- The challenge sample response may or may not include `asset_type`; confirm against the original PDF.
