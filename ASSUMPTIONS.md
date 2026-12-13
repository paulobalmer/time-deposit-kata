# Assumptions

What the brief left open, what I assumed, and why.

## Language and stack

- **Java, upgraded to Java 25 and Spring Boot 4.1.** The brief names JDK 17 as the starter's prerequisite, not as a
  requirement for the solution. I used the current LTS and Spring Boot line.
- **PostgreSQL** as the database, with Flyway migrations. The brief asks for a database and Testcontainers but names
  no database.

## Calculation

- **Preserve the results bit for bit, including the `double` arithmetic.** The calculator keeps computing in
  `double`, so the in-memory result can carry floating-point noise, e.g. `1237654.3099999998` for 1,234,567.89
  on a student plan. The tests assert these exact values, so no rounding or `BigDecimal` "fix" was slipped in.
- **The stored and returned balance is rounded to cents (half-up).** Interest is always rounded to cents and
  starting balances have cents, so rounding only removes floating-point noise: `1237654.3099999998` is stored as
  `1237654.31`. The next run then starts from the exact cent value instead of the noisy `double`.
- **Every update call applies one more month of interest.** The calculator records `lastInterestAppliedDate` but
  never reads it, and the brief says it "adds one month of interest" per call. So the endpoint does not skip
  deposits that already earned interest for that date or month, and it is not idempotent. Preventing double
  application would change the calculator's behaviour.
- **`lastInterestAppliedDate` is set when the unrounded interest is greater than zero**, even when it rounds to
  `0.00` (e.g. 1.00 on premium). This is the existing behaviour and is kept.
- **An as-of date before the opening date earns nothing** (negative age ≤ 30), as in the original code.
- **Unknown plan types are stored and returned as they are**, and earn nothing.
- **`planType` is required.** The column is `NOT NULL`, and the refactored lookup rejects `null`. The original code
  only failed on `null` once a deposit was older than 30 days. Invalid input is out of scope according to the brief.
- **Withdrawals do not change the balance or the interest.** The calculator ignores them, and the brief only asks
  to store and return them. I assume `balance` is already net of withdrawals.

## API

- **`GET /time-deposits`** retrieves all time deposits, ordered by `id`, each with its withdrawals (ordered by
  date, then id). There is **no pagination**, because the brief asks for "all".
- **`POST /time-deposits/balance-updates?date=yyyy-MM-dd`** updates all balances. I used `POST` because the call is
  not idempotent (see above), so `PUT`/`PATCH` would be misleading.
- **The update returns 200 with all deposits after the update**, in the same shape as the GET, so the caller sees
  the result without a second call.
- **"Today" is the server's default time zone date**, read from an injectable `Clock` (fixed in the tests).
- **The date is ISO-8601 (`2024-02-15`).** An invalid date returns 400 with RFC 9457 problem details, and nothing
  is updated.
- **Amounts are JSON numbers with two decimals** (`250.00`), not strings, as the contract's `number` type implies.
- **Fields are returned in the order of the brief:** `id`, `planType`, `balance`, `openedDate`,
  `lastInterestAppliedDate`, `withdrawals`. `lastInterestAppliedDate` is `null` until interest is applied.
- **No authentication or authorization.** The brief does not ask for it. A real banking API would need it before
  going anywhere near production.

## Persistence

- **Table and column names exactly as in the brief** (`timeDeposits`, `planType`, `timeDepositId`, …). PostgreSQL
  folds unquoted names to lower case, so they are quoted identifiers.
- **Decimal is `NUMERIC(19,2)`, Integer ids are `INTEGER` identity columns**, and `withdrawals.timeDepositId` is a
  foreign key with an index.
- **Seeding is a Flyway migration in its own location (`db/seed`)**, loaded when the application runs locally but
  not in the integration tests, which load their own data. No endpoint creates deposits or withdrawals.
- **The update is all or nothing.** It runs in one transaction and locks the deposits (`SELECT … FOR UPDATE`), so
  two concurrent update calls are serialized instead of both applying interest to the same starting balance.
