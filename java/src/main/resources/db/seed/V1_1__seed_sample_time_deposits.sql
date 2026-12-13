-- Sample data for local runs. Not loaded by the integration tests.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic',   DATE '2024-01-01', NULL, 1234567.00),
    (2, 'basic',   DATE '2026-11-20', NULL,   10000.00),
    (3, 'student', DATE '2026-06-01', NULL,    5000.00),
    (4, 'student', DATE '2025-01-01', NULL,    5000.00),
    (5, 'premium', DATE '2026-10-15', NULL,   20000.00),
    (6, 'premium', DATE '2025-03-10', NULL,   75000.50),
    (7, 'gold',    DATE '2024-06-01', NULL,   10000.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 1,  250.00, DATE '2024-03-20'),
    (2, 1, 1000.00, DATE '2025-07-01'),
    (3, 4,  100.00, DATE '2025-09-15'),
    (4, 6, 5000.00, DATE '2026-01-31');

-- Explicit ids were inserted: move the identity sequences past them.
SELECT setval(pg_get_serial_sequence('"timeDeposits"', 'id'), (SELECT MAX("id") FROM "timeDeposits"));
SELECT setval(pg_get_serial_sequence('"withdrawals"', 'id'), (SELECT MAX("id") FROM "withdrawals"));
