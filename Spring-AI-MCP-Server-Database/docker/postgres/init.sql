-- Local learning fixtures; all event_time values represent UTC.

CREATE TABLE payment_processing (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    event_time TIMESTAMP(6) WITHOUT TIME ZONE NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_payment_processing_txn_time ON payment_processing (transaction_id, event_time);
INSERT INTO payment_processing (transaction_id, event_time, status, detail) VALUES

    ('TXN10001', '2026-12-25 10:00:04', 'PROCESSING', 'Payment submitted'),
    ('TXN10001', '2026-12-25 10:00:05', 'FAILED', 'Payment gateway timeout'),
    ('TXN10002', '2026-12-25 11:00:04', 'PROCESSED', 'Payment gateway confirmed'),
    ('TXN10003', '2026-12-25 12:00:04', 'PROCESSING', 'Awaiting gateway confirmation');

CREATE TABLE settlement (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    event_time TIMESTAMP(6) WITHOUT TIME ZONE NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_settlement_txn_time ON settlement (transaction_id, event_time);
INSERT INTO settlement (transaction_id, event_time, status, detail) VALUES

    ('TXN10002', '2026-12-25 11:00:05', 'SETTLED', 'Settlement confirmed');

CREATE TABLE transaction_audit (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    event_time TIMESTAMP(6) WITHOUT TIME ZONE NOT NULL,
    status VARCHAR(40) NOT NULL,
    detail VARCHAR(255) NOT NULL
);
CREATE INDEX ix_transaction_audit_txn_time ON transaction_audit (transaction_id, event_time);
INSERT INTO transaction_audit (transaction_id, event_time, status, detail) VALUES

    ('TXN10001', '2026-12-25 10:00:06', 'FAILURE_RECORDED', 'Failure recorded by audit service'),
    ('TXN10002', '2026-12-25 11:00:06', 'SUCCESS_RECORDED', 'Settlement recorded by audit service'),
    ('TXN10003', '2026-12-25 12:00:06', 'PENDING_RECORDED', 'Processing event recorded by audit service');

CREATE ROLE transaction_reader LOGIN PASSWORD 'demo-reader-password';

GRANT CONNECT ON DATABASE transaction_db TO transaction_reader;

GRANT USAGE ON SCHEMA public TO transaction_reader;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;

GRANT SELECT ON TABLE payment_processing, settlement, transaction_audit TO transaction_reader;
