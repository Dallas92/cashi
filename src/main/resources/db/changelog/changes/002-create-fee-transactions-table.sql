--liquibase formatted sql

--changeset daulet.bulegenov:002-create-fee-transactions-table
CREATE TABLE feew.fee_transactions (
    transaction_id VARCHAR(64) NOT NULL PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    asset VARCHAR(10) NOT NULL,
    asset_type VARCHAR(10) NOT NULL,
    type VARCHAR(50) NOT NULL,
    fee NUMERIC(19, 2) NOT NULL,
    rate NUMERIC(10, 6) NOT NULL,
    state VARCHAR(50) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
