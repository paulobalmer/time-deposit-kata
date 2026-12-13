TRUNCATE TABLE "withdrawals", "timeDeposits" RESTART IDENTITY;

INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic',   DATE '2024-01-01', NULL,              1234567.00),
    (2, 'student', DATE '2024-01-01', NULL,              1234567.89),
    (3, 'premium', DATE '2024-01-01', NULL,                10000.00),
    (4, 'gold',    DATE '2023-01-01', DATE '2023-06-01',     500.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 1, 1000.00, DATE '2024-02-01'),
    (2, 1,  250.50, DATE '2024-01-20'),
    (3, 3,   99.99, DATE '2024-01-05');
