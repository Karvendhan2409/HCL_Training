USE bank_transfer_lab;

UPDATE accounts
SET balance = 1000.00
WHERE account_id = 1;

START TRANSACTION;

SELECT balance AS balance_read_by_session_a
FROM accounts
WHERE account_id = 1;

-- Give session B time to read the same starting balance and commit first.
SELECT SLEEP(8) AS wait_for_session_b;

-- This is a lost-update write because it uses the stale value read above.
UPDATE accounts
SET balance = 900.00
WHERE account_id = 1;

COMMIT;

SELECT balance AS final_balance_after_lost_update
FROM accounts
WHERE account_id = 1;
