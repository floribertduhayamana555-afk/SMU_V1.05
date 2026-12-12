-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-12T03:18:08.182650100
-- Schéma: public
-- Nombre de tables: 2

SET search_path TO public;

-- Table: incidents
CREATE TABLE IF NOT EXISTS incidents (
    incident_id VARCHAR(255),
    incident_code VARCHAR(255),
    incident_name VARCHAR(255),
    product_code VARCHAR(255),
    product_name VARCHAR(255),
    qty DOUBLE PRECISION,
    price DOUBLE PRECISION,
    amount DOUBLE PRECISION,
    purchase_code VARCHAR(255),
    record_date VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    username VARCHAR(255),
    status VARCHAR(255),
    created_date VARCHAR(255),
    created_at VARCHAR(255),
    created_month VARCHAR(255),
    created_year VARCHAR(255),
    PRIMARY KEY (incident_id)
);

-- Table: operations
CREATE TABLE IF NOT EXISTS operations (
    operation_id VARCHAR(255),
    operation_code VARCHAR(255),
    operation_name VARCHAR(255),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    record_date VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    username VARCHAR(255),
    status VARCHAR(255),
    created_date VARCHAR(255),
    created_at VARCHAR(255),
    created_month VARCHAR(255),
    created_year VARCHAR(255),
    PRIMARY KEY (operation_id)
);

