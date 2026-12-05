# 09 README and architecture docs

**Branch:** `feature/readme-docs`

## User story

As a **reviewer or new developer**, I want a README that explains the architecture, setup and execution, so that I can understand, run and test the project without asking anyone.

## Acceptance criteria

- Given the README, when I follow the setup steps on a clean Mac or Linux machine, then I can start the database, Restate and the application.
- Given the README, when I read the architecture section, then I understand the flow from request to workflow to database, with a diagram.
- Given the README, when I want to run the tests, then the exact command is documented.
- The README links to the original challenge requirements in `docs/challenge-requirements.md`.
- Each design decision with a trade-off (for example the simulated charge, rounding mode, idempotency) is explained briefly.

## Notes

- Written last, so it describes what actually exists. We keep a list of items worth documenting as the other features are built.
