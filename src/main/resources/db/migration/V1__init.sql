-- Flyway migration: initial schema
CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY,
    external_id VARCHAR(100) NOT NULL,
    account_id VARCHAR(100) NOT NULL,
    merchant_id VARCHAR(100),
    merchant_category VARCHAR(100),
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    country VARCHAR(2),
    channel VARCHAR(10) NOT NULL,
    device_id VARCHAR(100),
    location_lat DOUBLE PRECISION,
    location_lon DOUBLE PRECISION
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_transactions_external_id ON transactions(external_id);

CREATE TABLE IF NOT EXISTS fraud_alerts (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
    account_id VARCHAR(100) NOT NULL,
    risk_score INT NOT NULL,
    summary VARCHAR(1000),
    flags_json TEXT,
    created_at TIMESTAMPTZ NOT NULL
);
