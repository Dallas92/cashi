# 10 Kotlin linter and formatter

**Branch:** `feature/kotlin-linter`

## User story

As a **developer on the team**, I want the code formatted automatically in one shared style, so that every contributor's code looks the same and reviews focus on logic, not formatting.

## Acceptance criteria

- Given badly formatted Kotlin code, when I run `./mvnw ktlint:format`, then it is rewritten in the project style.
- Given badly formatted Kotlin code, when I run `./mvnw ktlint:check` or `./mvnw verify`, then the build fails and lists the violations.
- Given the hook is enabled, when I commit staged Kotlin files, then they are formatted and the formatted version is committed.
- Given two developers with the same `.editorconfig`, when they format the same code, then the result is identical, including in IntelliJ.

## Notes

- ktlint through `ktlint-maven-plugin`; rules live in `.editorconfig` (4 spaces, max line 120, `ktlint_official` style).
- The hook lives in `.githooks/pre-commit`. Each developer enables it once with `git config core.hooksPath .githooks`.
- No CI check for now. Developers who skip the hook or commit with `--no-verify` can still push unformatted code.
