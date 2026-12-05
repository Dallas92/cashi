# Known limitations

What the service does not do, and what to change before using it for real.

## Workflow and tracing

- **The trace ID stops at Restate.** The request's trace ID is in every API log line and in the `X-Trace-Id` header, but it is not passed to the workflow, so the workflow's own log lines (such as the charge) show a different trace ID. The Restate SDK has a Micrometer interceptor that could close this.
- **No automated test for Restate's durability.** Resuming after a crash and retrying a failed charge rely on Restate's journal and were only checked by hand (see [testing.md](testing.md)).
- **The charge is simulated.** There is no payment system; the charge step returns a reference. It is a real durable step, so a real call can replace it.

## Security

- **Restate ports are open.** The Restate ingress (8081) and admin (9070) ports have no authentication. Anyone who can reach port 8081 can start the workflow directly and skip the API's login. That is fine locally; in a real deployment keep those ports private or enable Restate's request identity keys.
- **Basic authentication over plain HTTP.** Use HTTPS in any real deployment.
- **One shared login.** The username and password come from configuration (`API_USERNAME`, `API_PASSWORD`) and the defaults are public in the repository. There is no per-client identity, no rate limiting and no audit trail.

## Operations

- **No CI.** Tests run only locally; there is no GitHub Actions workflow.
- **Minimal observability.** Logs are plain text, not JSON, and only `/actuator/health` is exposed: there are no metrics and no Restate health check.
- **Temporary data.** PostgreSQL in Docker Compose uses in-memory storage, so every `docker compose up` starts empty.

## Behaviour

- **A maximum amount of 1,000,000,000** is our own choice (see the assumptions in the docs index).
- **Restate keeps finished workflows for 24 hours.** The database lookup in the first workflow step covers older repeats; see [feature 05](features/05-fee-processing.md).
