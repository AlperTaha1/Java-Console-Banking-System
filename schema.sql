CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE IF NOT EXISTS accounts
(
    tckn       VARCHAR(11) PRIMARY KEY,
    iban       VARCHAR(50) UNIQUE NOT NULL,
    owner_name VARCHAR(100)       NOT NULL,
    balance    DOUBLE DEFAULT 0.0,
    password   VARCHAR(50)        NOT NULL
);

CREATE TABLE IF NOT EXISTS transactions
(
    id               INT AUTO_INCREMENT PRIMARY KEY,
    iban             VARCHAR(50),
    amount           DOUBLE,
    type             VARCHAR(20),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (iban) REFERENCES accounts (iban)
);