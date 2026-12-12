-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-08T19:11:41.957997200
-- Schéma: public
-- Nombre de tables: 2

SET search_path TO public;

-- Table: invoices
CREATE TABLE IF NOT EXISTS invoices (
    invoice_id VARCHAR(255),
    invoice_code VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    amount DOUBLE PRECISION,
    qty DOUBLE PRECISION,
    username VARCHAR(255),
    status VARCHAR(255),
    customer_fullname VARCHAR(255),
    customer_phone VARCHAR(255),
    record_date VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (invoice_id)
);

-- Table: invoice_dets
CREATE TABLE IF NOT EXISTS invoice_dets (
    invoice_det_id VARCHAR(255),
    invoice_det_code VARCHAR(255),
    invoice_code VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    drug_code VARCHAR(255),
    drug_name VARCHAR(255),
    qty DOUBLE PRECISION,
    price DOUBLE PRECISION,
    amount DOUBLE PRECISION,
    username VARCHAR(255),
    record_date VARCHAR(255),
    status VARCHAR(255),
    customer_fullname VARCHAR(255),
    customer_phone VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (invoice_det_id)
);

