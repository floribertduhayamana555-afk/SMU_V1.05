-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-15T19:01:46.321506800
-- Schéma: public
-- Nombre de tables: 2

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

-- Table: stock_dets
CREATE TABLE IF NOT EXISTS stock_dets (
    stock_det_id VARCHAR(255),
    stock_det_code VARCHAR(255),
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
    PRIMARY KEY (stock_det_id)
);

