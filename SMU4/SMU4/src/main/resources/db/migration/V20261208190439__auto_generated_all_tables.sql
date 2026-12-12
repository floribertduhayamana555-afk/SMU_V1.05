-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-08T19:04:39.495959800
-- Schéma: public
-- Nombre de tables: 2

SET search_path TO public;

-- Table: purchases
CREATE TABLE IF NOT EXISTS purchases (
    purchase_id VARCHAR(255),
    purchase_code VARCHAR(255),
    invoice_date VARCHAR(255),
    price DOUBLE PRECISION,
    qty DOUBLE PRECISION,
    supplier_code VARCHAR(255),
    supplier_name VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    username VARCHAR(255),
    record_date VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (purchase_id)
);

-- Table: purchase_dets
CREATE TABLE IF NOT EXISTS purchase_dets (
    purchase_det_id VARCHAR(255),
    purchase_det_code VARCHAR(255),
    purchase_code VARCHAR(255),
    invoice_number VARCHAR(255),
    invoice_date VARCHAR(255),
    lot VARCHAR(255),
    supplier_code VARCHAR(255),
    supplier_name VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    drug_name VARCHAR(255),
    drug_code VARCHAR(255),
    qty DOUBLE PRECISION,
    expiration VARCHAR(255),
    expiration_status VARCHAR(255),
    expiration_validator VARCHAR(255),
    pa DOUBLE PRECISION,
    amount DOUBLE PRECISION,
    record_date VARCHAR(255),
    issued_by VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    family_code VARCHAR(255),
    family_name VARCHAR(255),
    unit_code VARCHAR(255),
    unit_name VARCHAR(255),
    type_code VARCHAR(255),
    type_name VARCHAR(255),
    package_code VARCHAR(255),
    package_name VARCHAR(255),
    dosage VARCHAR(255),
    PRIMARY KEY (purchase_det_id)
);

