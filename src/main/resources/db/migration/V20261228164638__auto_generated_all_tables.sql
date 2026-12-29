-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-28T16:46:38.018968600
-- Schéma: public
-- Nombre de tables: 1
-- Nombre de modifications ALTER: 0

SET search_path TO public;

-- Table: stocks
CREATE TABLE IF NOT EXISTS stocks (
    stock_id VARCHAR(255),
    stock_code VARCHAR(255),
    product_code VARCHAR(255),
    product_name VARCHAR(255),
    shelf_code VARCHAR(255),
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
    created_year VARCHAR(255),
    PRIMARY KEY (stock_id)
);

-- ⚠️ AVERTISSEMENTS :
--   - Identifiant PostgreSQL invalide: 'StockChechedBooks' (@Table de StockChechedBook). Utilisez uniquement [a-z][a-z0-9_]*. Corrigez l'annotation @Table / @Column correspondante.
