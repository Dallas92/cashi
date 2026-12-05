# Fee Workflow Service

A REST API that calculates, charges and records the fee for a transaction, built with Kotlin and Spring Boot. The fee workflow runs on [Restate](https://restate.dev/).

Challenge requirements: [docs/challenge-requirements.md](docs/challenge-requirements.md)

## Status

| Area | State |
|------|-------|
| Fee calculation (Mobile Top Up, 0.15%) | Done |
| Database and Liquibase migrations | Done: `feew.fee_transactions` table, entity, repository and service. The endpoint does not store results yet |
| REST endpoint `POST /transaction/fee` | Done: validation and error handling, calculates the fee without storing it |
| Restate workflow | Planned |

The planned features, with user stories and acceptance criteria, are in [docs/](docs/README.md).

## Tech stack

- Kotlin 2.4, Java 21, Spring Boot 4, Maven (wrapper included)
- PostgreSQL 17 (Docker), Liquibase, Spring Data JPA
- Restate (workflow engine, not added yet)
- springdoc-openapi (Swagger UI) for API documentation
- ktlint for code style

## Architecture

Component, flow and data model diagrams are in [docs/architecture.md](docs/architecture.md).

## Getting started

Requirements: Java 21 and Docker Desktop.

Start the database (database `cashi`, schema `feew`, user `user`, password `password`; data is kept in memory and wiped when the container stops):

```bash
docker compose up -d
```

Run the application:

```bash
./mvnw spring-boot:run
```

Run the tests (no database needed, they use an in-memory H2 database):

```bash
./mvnw test
```

Stop the database:

```bash
docker compose down
```

## API documentation

With the application running, Swagger UI is at http://localhost:8080/swagger-ui.html and the OpenAPI spec at http://localhost:8080/v3/api-docs.

## Project structure

Base package `com.cashi.feew`:

- `model`: data classes and enums
- `service`: business logic
- `fee`: fee rules, one per transaction type
- `exception`: custom exceptions
- `controller`, `dto`, `config`: REST layer, payload classes and Spring configuration
- `entity`, `repository`: JPA persistence

Database migrations are Liquibase formatted SQL files in `src/main/resources/db/changelog/changes/`.

## Development

### Code style

Kotlin code is checked and formatted with [ktlint](https://pinterest.github.io/ktlint/), configured in `.editorconfig`.

- Format all code: `./mvnw ktlint:format`
- Check only: `./mvnw ktlint:check` (also runs as part of `./mvnw verify`)
- Format automatically on every commit: run this once after cloning

```bash
git config core.hooksPath .githooks
```

The hook in `.githooks/pre-commit` formats the staged Kotlin files and adds them back to the commit.
