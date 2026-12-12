-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-10T13:17:32.917587200
-- Schéma: public
-- Nombre de tables: 1

SET search_path TO public;

-- Table: stocks
CREATE TABLE IF NOT EXISTS stocks (
    stock_id VARCHAR(255),
    stock_code VARCHAR(255),
    product_code VARCHAR(255),
    product_name VARCHAR(255),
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
    created_year VARCHAR(255),
    PRIMARY KEY (stock_id)
);

