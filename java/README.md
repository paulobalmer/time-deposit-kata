# Time Deposit API (Java)

A REST API and PostgreSQL persistence around the existing `TimeDepositCalculator`.

- Java 25, Spring Boot 4.1, Spring Data JPA, Flyway, PostgreSQL 17
- Contract-first: [`src/main/resources/static/openapi.yaml`](src/main/resources/static/openapi.yaml) generates the
  REST interface and DTOs (openapi-generator), which the controller implements
- Hexagonal architecture, enforced by ArchUnit
- Tests: characterization tests with literal values, plus integration tests against a real PostgreSQL (Testcontainers)

See [`../ASSUMPTIONS.md`](../ASSUMPTIONS.md) for the decisions where the brief was silent.

## Prerequisites

- JDK 25
- Maven 3.9+
- Docker (for the database and for the tests)

## Run

```bash
cd java
mvn spring-boot:run
```

Spring Boot starts PostgreSQL from [`compose.yaml`](compose.yaml), Flyway creates the tables and loads the sample
data (`src/main/resources/db/seed`), and the API listens on `http://localhost:8080`.

To start from the sample data again: `docker compose down -v` (in `java/`), then run again.

To run against a throw-away Testcontainers database instead of Docker Compose: `mvn spring-boot:test-run`.

## Use the API from Swagger UI

1. Open <http://localhost:8080/swagger-ui.html>. It shows the contract `openapi.yaml`.
2. **Retrieve all time deposits:** `GET /time-deposits` → *Try it out* → *Execute*.
3. **Update all balances:** `POST /time-deposits/balance-updates` → *Try it out*. Leave `date` empty to use today,
   or enter an as-of date such as `2024-02-15` → *Execute*. The response lists all deposits after the update.

Each update call adds one more month of interest; it is not idempotent.

The same from the command line:

```bash
curl http://localhost:8080/time-deposits
curl -X POST "http://localhost:8080/time-deposits/balance-updates?date=2024-02-15"
curl -X POST "http://localhost:8080/time-deposits/balance-updates"   # as of today
```

Example response item:

```json
{
  "id": 1,
  "planType": "basic",
  "balance": 1235595.81,
  "openedDate": "2024-01-01",
  "lastInterestAppliedDate": "2024-02-15",
  "withdrawals": [ { "id": 1, "amount": 250.00, "date": "2024-03-20" } ]
}
```

Outside the two endpoints: `GET /actuator/health`, the contract at `/openapi.yaml` and Swagger UI.

## Test

```bash
cd java
mvn test
```

| Test | What it proves |
|------|----------------|
| `TimeDepositCalculatorTest` | The calculator's results are unchanged. Every expected value is a literal captured from the original code before refactoring: age limits per plan, half-up rounding, the `double` arithmetic, `lastInterestAppliedDate`, unknown plans, several calls. |
| `InterestPoliciesTest` | A new plan can be added without changing the calculator. |
| `TimeDepositApiIntegrationTest` | HTTP → service → PostgreSQL: response shape and field order, update with and without a date, persisted balances, repeated updates, invalid date → 400, exactly two business endpoints. |
| `ArchitectureTest` | Dependencies point inwards: domain ← application ← adapters. |

## Design

```
org.ikigaidigital
├── TimeDeposit, TimeDepositCalculator, Withdrawal, Amounts   domain (no framework)
├── interest/            InterestPolicy per plan type (strategy) + InterestPolicies registry
├── application/         TimeDepositService (use cases, transactions)
│   └── port/in, port/out
├── adapter/in/web/      TimeDepositController, implements the generated TimeDepositsApi
├── adapter/out/persistence/   JPA entities and repositories, implements the outbound ports
└── config/              wires the framework-free domain and application into Spring
```

- **Calculator.** `TimeDepositCalculator.updateBalance(List<TimeDeposit>, LocalDate)` keeps its signature and its
  results. The per-plan `if` chain became one `InterestPolicy` per plan type, looked up in `InterestPolicies`.
  A new plan or a different rule (tiers, withdrawals, compounding) is a new `InterestPolicy`, and the loop does
  not change. The interest arithmetic is still `balance * annualRate / 12` in `double`, then
  `new BigDecimal(interest).setScale(2, HALF_UP)`, so the results are bit-for-bit the same.
- **Money.** The database stores `NUMERIC(19,2)`. The calculator's `double` balance is rounded to cents when it
  is stored or returned. This only removes floating-point noise, e.g. `1237654.3099999998` → `1237654.31`.
- **Update.** One transaction: it locks all deposits (`SELECT … FOR UPDATE`), runs the calculator and saves the
  result, so two concurrent updates cannot both start from the same balance.
- **Reads.** Two queries (deposits, withdrawals), whatever the number of deposits, so there is no N+1.
