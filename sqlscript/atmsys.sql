-- Select the database to work with
USE atm_system;

-- ==============================
-- Create Users Table
-- ==============================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,    -- Unique ID for each user, auto-incremented
    card_no VARCHAR(20) UNIQUE NOT NULL,  -- Card number (must be unique)
    name VARCHAR(100) NOT NULL,           -- User's name
    acc_type VARCHAR(50) NOT NULL,        -- Account type (Savings/Current)
    pin VARCHAR(10) NOT NULL,             -- PIN code
    balance DECIMAL(10,2) DEFAULT 0.00    -- Current balance, default 0
);

-- ==============================
-- Create Transactions Table
-- ==============================
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,    -- Unique transaction ID
    user_id INT NOT NULL,                  -- User ID (foreign key)
    tx_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- Transaction timestamp, defaults to now
    tx_type VARCHAR(20),                   -- Type of transaction (DEPOSIT, WITHDRAW, etc.)
    amount DECIMAL(10,2),                  -- Transaction amount
    note VARCHAR(100),                      -- Optional note
    FOREIGN KEY (user_id) REFERENCES users(id) -- Enforces referential integrity
);

-- ==============================
-- Insert initial example users
-- ==============================
INSERT INTO users (card_no, name, acc_type, pin, balance) VALUES
('1111222233334444', 'Alice', 'Savings', '1234', 1000.00),
('2222333344445555', 'Bob', 'Current', '4321', 500.00),
('3333444455556666', 'Charlie', 'Savings', '9876', 1500.00);

-- Insert initial transactions for the above users
INSERT INTO transactions (user_id, tx_type, amount, note) VALUES
(1, 'DEPOSIT', 1000.00, 'Initial deposit'),
(2, 'DEPOSIT', 500.00, 'Initial deposit'),
(3, 'DEPOSIT', 1500.00, 'Initial deposit');

-- ==============================
-- Delete all data using safe update off
-- ==============================
-- Disable safe update mode to allow deleting all rows without WHERE clause
SET SQL_SAFE_UPDATES = 0;

-- Delete all transactions first because of foreign key constraint
DELETE FROM transactions;

-- Delete all users
DELETE FROM users;

-- Re-enable safe update mode (optional)
SET SQL_SAFE_UPDATES = 1;

-- ==============================
-- Reset auto-increment of users table
-- ==============================
ALTER TABLE users AUTO_INCREMENT = 1;  -- IDs will start from 1 again

-- ==============================
-- Alternative method using TRUNCATE
-- ==============================
-- Disable foreign key checks to allow truncating tables with FK constraints
SET FOREIGN_KEY_CHECKS = 0;

-- TRUNCATE TABLE deletes all rows and resets auto-increment
TRUNCATE TABLE transactions;
TRUNCATE TABLE users;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- ==============================
-- Insert new users after clearing the table
-- ==============================
INSERT INTO users (card_no, name, acc_type, pin, balance) VALUES
('06925105101003', 'Rimpy Vincent Gomes', 'Savings', '1003', 2000.00),
('06925105101006', 'Sadik-Ul-Islam Khan', 'Current', '1006', 3000.00),
('06925105101026', 'Brandon Joseph Mazumdar', 'Current', '1026', 5000.00);

-- Insert corresponding transactions using correct user IDs
INSERT INTO transactions (user_id, tx_type, amount, note) VALUES
(1, 'DEPOSIT', 2000.00, 'Initial deposit'),
(2, 'DEPOSIT', 3000.00, 'Initial deposit'),
(3, 'DEPOSIT', 5000.00, 'Initial deposit');


SELECT * FROM users;
SELECT * FROM transactions;
