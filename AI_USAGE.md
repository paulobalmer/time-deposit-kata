# AI usage

## Agent setup

A **single agent**: Claude Code (CLI) running in the repository, with a personal skill (`senior-java-fullstack`)
that sets the stack conventions (Java/Spring Boot versions, DTOs, ProblemDetail errors, Testcontainers instead of
H2, ArchUnit). No sub-agents.

How the agent worked:

1. Reviewed the repository for anything suspicious before running it (build files, git hooks, lock files).
2. Ran the **original** calculator on a set of edge cases to capture the expected values, and wrote them as
   literal assertions in `TimeDepositCalculatorTest` (21 tests, green against the original code).
3. Refactored the calculator into per-plan `InterestPolicy` strategies, and re-ran the same tests unchanged.
4. Wrote the OpenAPI contract, then the hexagonal layers, the Flyway migrations and the Testcontainers integration
   tests. The expected values for the integration scenarios also came from the original calculator.
5. Started the application with Docker Compose and called both endpoints and Swagger UI. This caught two problems
   the first tests had missed (Jackson 3 field ordering, and Swagger UI disabled with the API docs). Both were fixed
   and are now covered by a test.

I reviewed every change and decided on the assumptions.

## Model

- Claude Opus 5.5 (`claude-opus-5-5`) in Claude Code.

## Cost

- Approximately **US$ 3.66** for this exercise (as reported by Claude Code's `/usage`).
