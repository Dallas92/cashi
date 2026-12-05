# 02 API contract: plan

How the story in [spec.md](spec.md) is built. The spec says what and why; this says how.

## Design

- The endpoint needs basic authentication (user and password from `application.yaml` placeholders, see the README). Every response carries the request's trace ID in the `X-Trace-Id` header.
- Code lives in `controller` (`FeeApi` holds the endpoint mapping and all Swagger annotations, `FeeController` implements it, plus `GlobalExceptionHandler`), `dto` (request, response and error classes) and `config` (`ClockConfig`, `SecurityConfig`, `OpenApiConfig`).
- Since feature 04 the endpoint validates the request with `FeeCalculatorService.validate` and then runs the fee workflow; the result is stored and returned.
- The controller tests are `@WebMvcTest` tests with a fake workflow, so they need neither the database nor Restate; the BDD scenarios cover the same behaviour in readable form.
