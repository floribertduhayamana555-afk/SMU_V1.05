-- MIGRATION STOCKS TABLE
-- Date: 2026-12-18
-- Service: STOCKS

SET search_path TO public;

-- Table: stocks
CREATE TABLE IF NOT EXISTS stocks (
    stock_id VARCHAR(255) PRIMARY KEY,
    stock_code VARCHAR(255),
    product_code VARCHAR(255),
    product_name VARCHAR(255),
    shelf_name VARCHAR(255),
    lot VARCHAR(255),
    family_code VARCHAR(255),
    family_name VARCHAR(255),
    unit_code VARCHAR(255),
    unit_name VARCHAR(255),
    type_code VARCHAR(255),
    type_name VARCHAR(255),
    package_code VARCHAR(255),
    package_name VARCHAR(255),
    dosage VARCHAR(255),
    qty DOUBLE PRECISION,
    amount DOUBLE PRECISION,
    record_date VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    expiration VARCHAR(255),
    status VARCHAR(255),
    created_date VARCHAR(255),
    created_at VARCHAR(255),
    created_month VARCHAR(255),
    created_year VARCHAR(255)
);

-- Indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_stocks_stock_code ON stocks(stock_code);
CREATE INDEX IF NOT EXISTS idx_stocks_product_code ON stocks(product_code);
CREATE INDEX IF NOT EXISTS idx_stocks_pharma_code ON stocks(pharma_code);
CREATE INDEX IF NOT EXISTS idx_stocks_status ON stocks(status);
CREATE INDEX IF NOT EXISTS idx_stocks_expiration ON stocks(expiration);
CREATE INDEX IF NOT EXISTS idx_stocks_created_date ON stocks(created_date);
