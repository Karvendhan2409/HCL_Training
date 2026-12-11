DROP DATABASE IF EXISTS bank_transfer_lab;
CREATE DATABASE bank_transfer_lab;
USE bank_transfer_lab;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL CHECK (balance >= 0)
);

CREATE TABLE transfer_log (
    transfer_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account_id INT NOT NULL,
    to_account_id INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    transfer_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transfer_from
        FOREIGN KEY (from_account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_transfer_to
        FOREIGN KEY (to_account_id) REFERENCES accounts (account_id)
);

INSERT INTO accounts (account_id, account_holder, balance) VALUES
    (1, 'Aarav Sharma', 1000.00),
    (2, 'Ananya Rao', 500.00);

DROP PROCEDURE IF EXISTS transfer_money;
DELIMITER //
CREATE PROCEDURE transfer_money(
    IN from_account_id INT,
    IN to_account_id INT,
    IN amount DECIMAL(12, 2)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'Transfer failed; transaction rolled back.' AS result;
    END;

    START TRANSACTION;

    UPDATE accounts
    SET balance = balance - amount
    WHERE account_id = from_account_id
      AND balance >= amount;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Source account is missing or has insufficient funds';
    END IF;

    UPDATE accounts
    SET balance = balance + amount
    WHERE account_id = to_account_id;

    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Destination account does not exist';
    END IF;

    INSERT INTO transfer_log (from_account_id, to_account_id, amount)
    VALUES (from_account_id, to_account_id, amount);

    COMMIT;
    SELECT 'Transfer committed successfully.' AS result;
END//
DELIMITER ;

-- Successful transfer: 200 moves from account 1 to account 2.
CALL transfer_money(1, 2, 200.00);

SELECT account_id, account_holder, balance
FROM accounts
ORDER BY account_id;

-- Forced failure: account 1 does not have enough money.
CALL transfer_money(1, 2, 5000.00);

SELECT account_id, account_holder, balance
FROM accounts
ORDER BY account_id;

SELECT transfer_id, from_account_id, to_account_id, amount
FROM transfer_log
ORDER BY transfer_id;
