# 10 Swagger API documentation

**Branch:** `feature/swagger`

## User story

As an **API client or reviewer**, I want interactive API documentation generated from the code, so that I can see the endpoint, its fields and its errors, and try a request without extra tools.

## Acceptance criteria

- Given the application is running, when I open `/swagger-ui.html`, then I see the fee endpoint with its description.
- Given the Swagger UI, when I open the fee endpoint, then the request body is prefilled with the challenge sample and I can send it with "Try it out".
- Given the OpenAPI spec at `/v3/api-docs`, when I read it, then it lists the 200, 400 and 422 responses and uses the same snake_case field names as the real API.

## Notes

- Uses `springdoc-openapi-starter-webmvc-ui` (version 3.x, built for Spring Boot 4).
- Descriptions and examples come from `@Operation`, `@ApiResponse` and `@Schema` annotations on the controller and DTOs.
- Snake_case names are set with `@JsonNaming` on the DTOs, because springdoc ignores the global Jackson naming setting.
- Swagger UI and the API docs are enabled by default. For production, disable them with `springdoc.api-docs.enabled=false` and `springdoc.swagger-ui.enabled=false`.
