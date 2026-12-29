-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-29T10:12:57.067540200
-- Schéma: public
-- Nombre de tables: 2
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

-- Table: stock_checked_books
CREATE TABLE IF NOT EXISTS stock_checked_books (
    stock_checked_book_id VARCHAR(255),
    stock_checked_book_code VARCHAR(255),
    shelf_code VARCHAR(255),
    shelf_name VARCHAR(255),
    qty DOUBLE PRECISION,
    found_qty DOUBLE PRECISION,
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    username VARCHAR(255),
    status VARCHAR(255),
    qty_status VARCHAR(255),
    created_date VARCHAR(255),
    created_at VARCHAR(255),
    created_month VARCHAR(255),
    created_year VARCHAR(255),
    PRIMARY KEY (stock_checked_book_id)
);

