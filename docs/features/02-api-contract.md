# 02 API contract

**Branch:** `feature/api-contract`

## User story

As an **API client**, I want a clear `POST /transaction/fee` endpoint with a documented request and response, so that I can submit a transaction and understand the result and any errors.

## Acceptance criteria

- Given a valid request with `transaction_id`, `amount`, `asset`, `asset_type` and `type`, when it is posted, then the response is 200 and contains `transaction_id`, `amount`, `asset`, `asset_type`, `type`, `fee`, `state`, `rate`, `created_at` and `description`.
- Given a request with a missing or blank field, when it is posted, then the response is 400 and names the invalid field.
- Given a zero or negative `amount`, when it is posted, then the response is 400.
- Given an `amount` with more decimals than the asset type allows (2, for both FIAT and CRYPTO), when it is posted, then the response is 400.
- Given an unknown `asset`, `asset_type` or `type`, or malformed JSON, when it is posted, then the response is 400.
- Given an `amount` above 1,000,000,000, when it is posted, then the response is 400 and names `amount`, and nothing is processed.
- Given a `transaction_id` that was already processed, when it is posted again with a different amount, asset, asset type or type, then the response is 409, nothing is charged and the stored result is unchanged. The same details (for example `1000` and `1000.00`) return the stored result.
- Given an `asset` whose type differs from `asset_type` (for example `BTC` with `FIAT`), when it is posted, then the response is 400 and names `asset_type`.
- Field names use snake_case in JSON, set with `@JsonNaming` on the request and response DTOs.

## Format

- `amount` and `fee` always have 2 decimals for both FIAT and CRYPTO, for example `1000.00` and `1.50`. They are written in plain notation, never as `1E-8`.
- `created_at` is a UTC timestamp formatted like the challenge sample, for example `2023-08-30 15:42:17.610059`.
- `asset`, `asset_type`, `type` and `state` are enums with strict values, and matching is exact, including case:
  - `asset`: `USD`, `EUR` (FIAT) and `BTC`, `ETH`, `USDT` (CRYPTO).
  - `asset_type`: `FIAT` or `CRYPTO`, and it must match the asset's own type.
  - `type`: `Mobile Top Up`, `Bill Payment`, `International Transfer` (the last two are described in feature 01).
  - `state`: `SETTLED - PENDING FEE` for now.

Errors have this shape:

```json
{
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "details": [{ "field": "amount", "message": "must be greater than 0" }]
}
```

| Status | `error` | When |
|--------|---------|------|
| 400 | `VALIDATION_ERROR` | A field is missing, blank or invalid, the amount has too many decimals or is above 1,000,000,000, or `asset_type` does not match `asset` |
| 400 | `MALFORMED_REQUEST` | The body is missing, not JSON, or has an invalid enum value such as an unknown `asset`, `asset_type` or `type` |
| 401 | `UNAUTHORIZED` | The basic authentication credentials are missing or wrong |
| 409 | `TRANSACTION_CONFLICT` | The `transaction_id` was already processed with different details |
| 500 | `WORKFLOW_FAILED` | The fee workflow failed (feature 05) |
| 503 | `WORKFLOW_UNAVAILABLE` | Restate cannot be reached or did not answer within the timeout (feature 05) |
| 422 | `UNSUPPORTED_TRANSACTION_TYPE` | Defensive only: a known `type` has no fee rule configured. Not reachable through the API while every type has a rule |

## Notes

- The endpoint needs basic authentication (user and password from `application.yaml` placeholders, see the README). Every response carries the request's trace ID in the `X-Trace-Id` header.
- Code lives in `controller` (`FeeApi` holds the endpoint mapping and all Swagger annotations, `FeeController` implements it, plus `GlobalExceptionHandler`), `dto` (request, response and error classes) and `config` (`ClockConfig`, `SecurityConfig`, `OpenApiConfig`).
- Since feature 05 the endpoint validates the request with `FeeCalculatorService.validate` and then runs the fee workflow; the result is stored and returned.
- The controller tests are `@WebMvcTest` tests with a fake workflow, so they need neither the database nor Restate; the BDD scenarios (see [testing.md](../testing.md)) cover the same behaviour in readable form.
