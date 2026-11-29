-- ==========================================================
-- Online Banking System - MySQL Database Schema & Seed Data
-- Author: Navneet
-- ==========================================================

CREATE DATABASE IF NOT EXISTS banking_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE banking_db;

-- 1. Users Table (Authentication & Profile Details)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Accounts Table (Linked to Users via Foreign Key)
CREATE TABLE IF NOT EXISTS accounts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    balance DECIMAL(12, 2) NOT NULL DEFAULT 1000.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Transactions Table (ACID Fund Transfer Ledger)
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_account VARCHAR(20) NOT NULL,
    receiver_account VARCHAR(20) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    transaction_type VARCHAR(20) DEFAULT 'TRANSFER',
    description VARCHAR(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sender_account (sender_account),
    INDEX idx_receiver_account (receiver_account)
) ENGINE=InnoDB;

-- ==========================================================
-- Sample Seed Data for Testing & Verification
-- ==========================================================
INSERT IGNORE INTO users (id, username, email, password_hash) VALUES
(1, 'alice_demo', 'alice@bankdemo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6p1G1y5v9q8z3w2x1c0v9b8n7'),
(2, 'bob_demo', 'bob@bankdemo.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L8x6p1G1y5v9q8z3w2x1c0v9b8n7');

INSERT IGNORE INTO accounts (id, user_id, account_number, balance) VALUES
(1, 1, 'ACC1000000001', 1000.00),
(2, 2, 'ACC1000000002', 1000.00);

INSERT INTO transactions (sender_account, receiver_account, amount, transaction_type, description) VALUES
('ACC1000000001', 'ACC1000000002', 100.00, 'TRANSFER', 'Initial peer-to-peer transfer verification');
