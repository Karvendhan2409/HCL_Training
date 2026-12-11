USE bank_transfer_lab;

-- Wait until session A has acquired the row lock.
SELECT SLEEP(2) AS wait_for_session_a;

START TRANSACTION;

-- This statement blocks until session A commits.
SELECT balance AS balance_read_after_lock_released
FROM accounts
WHERE account_id = 1
FOR UPDATE;

UPDATE accounts
SET balance = balance - 200.00
WHERE account_id = 1;

COMMIT;

SELECT balance AS balance_after_session_b_commit
FROM accounts
WHERE account_id = 1;
