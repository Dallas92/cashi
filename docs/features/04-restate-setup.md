# 04 Restate setup

**Branch:** `feature/restate-setup`

## User story

As a **developer**, I want a Restate server running locally and our Kotlin service registered with it, so that I can build durable workflows on top of it.

## Acceptance criteria

- Given Docker Desktop is running, when I run `docker compose up -d`, then both Postgres and the Restate server start.
- Given the application is running, when I register it with Restate, then Restate lists the service and its handlers.
- Given the fee workflow (feature 05), when I call it through Restate, then I get a response.
- Given the setup steps in the documentation, when a new developer follows them, then they reach the same working state.

## Notes

- Restate runs in Docker and the app runs on the host, so the container must reach the app (for example through `host.docker.internal`). This is documented in the README, and the Compose file maps `host.docker.internal` for Linux too.
- Adds the Restate Kotlin SDK to `pom.xml`, with comments like the other dependencies.
- The app registers itself with Restate on startup (`RestateRegistrar`); if Restate is down it logs a warning and keeps running.
- Handlers use the SDK's reflection style: no `ctx` parameter, the first parameter is the request body.
