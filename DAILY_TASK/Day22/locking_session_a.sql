USE bank_transfer_lab;

UPDATE accounts
SET balance = 1000.00
WHERE account_id = 1;

START TRANSACTION;

SELECT balance AS balance_locked_by_session_a
FROM accounts
WHERE account_id = 1
FOR UPDATE;

-- Session B's SELECT ... FOR UPDATE will wait for this lock.
SELECT SLEEP(8) AS wait_for_session_b;

UPDATE accounts
SET balance = balance - 100.00
WHERE account_id = 1;

COMMIT;

SELECT balance AS final_balance_after_locking
FROM accounts
WHERE account_id = 1;
