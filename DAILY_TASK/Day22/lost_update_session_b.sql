USE bank_transfer_lab;

-- Wait until session A has opened its transaction and read 1000.
SELECT SLEEP(2) AS wait_for_session_a;

START TRANSACTION;

SELECT balance AS balance_read_by_session_b
FROM accounts
WHERE account_id = 1;

-- This write is based on the same stale starting balance.
UPDATE accounts
SET balance = 800.00
WHERE account_id = 1;

COMMIT;

SELECT balance AS balance_after_session_b_commit
FROM accounts
WHERE account_id = 1;
