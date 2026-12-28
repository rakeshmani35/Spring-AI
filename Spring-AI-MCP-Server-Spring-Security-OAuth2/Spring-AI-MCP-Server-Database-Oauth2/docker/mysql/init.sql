-- Local learning fixtures; all event_time values represent UTC.

USE transaction_db;

CREATE TABLE transaction_master (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    event_time DATETIME(6) NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_transaction_master_txn_time ON transaction_master (transaction_id, event_time);
INSERT INTO transaction_master (transaction_id, event_time, status, detail) VALUES

    ('TXN10001', '2026-12-25 10:00:01', 'CREATED', 'Payment request accepted'),
    ('TXN10002', '2026-12-25 11:00:01', 'CREATED', 'Payment request accepted'),
    ('TXN10003', '2026-12-25 12:00:01', 'CREATED', 'Payment request accepted');

CREATE TABLE transaction_validation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    event_time DATETIME(6) NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_transaction_validation_txn_time ON transaction_validation (transaction_id, event_time);
INSERT INTO transaction_validation (transaction_id, event_time, status, detail) VALUES

    ('TXN10001', '2026-12-25 10:00:02', 'VALIDATED', 'Validation successful'),
    ('TXN10002', '2026-12-25 11:00:02', 'VALIDATED', 'Validation successful'),
    ('TXN10003', '2026-12-25 12:00:02', 'VALIDATED', 'Validation successful');

CREATE TABLE fraud_check (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    event_time DATETIME(6) NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_fraud_check_txn_time ON fraud_check (transaction_id, event_time);
INSERT INTO fraud_check (transaction_id, event_time, status, detail) VALUES

    ('TXN10001', '2026-12-25 10:00:03', 'PASSED', 'Fraud checks passed'),
    ('TXN10002', '2026-12-25 11:00:03', 'PASSED', 'Fraud checks passed'),
    ('TXN10003', '2026-12-25 12:00:03', 'PASSED', 'Fraud checks passed');

CREATE USER 'transaction_reader'@'%' IDENTIFIED BY 'demo-reader-password';

GRANT SELECT ON transaction_db.transaction_master TO 'transaction_reader'@'%';

GRANT SELECT ON transaction_db.transaction_validation TO 'transaction_reader'@'%';

GRANT SELECT ON transaction_db.fraud_check TO 'transaction_reader'@'%';
