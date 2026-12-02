-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-02T18:12:19.142177100
-- Schéma: public
-- Nombre de tables: 12

SET search_path TO public;

-- Table: collines_quarters
CREATE TABLE IF NOT EXISTS collines_quarters (
    colline_quarter_id VARCHAR(255),
    zone_id VARCHAR(255),
    colline_quarter_name VARCHAR(255),
    PRIMARY KEY (colline_quarter_id)
);

-- Table: communes
CREATE TABLE IF NOT EXISTS communes (
    commune_id VARCHAR(255),
    province_id VARCHAR(255),
    commune_name VARCHAR(255),
    PRIMARY KEY (commune_id)
);

-- Table: drugs
CREATE TABLE IF NOT EXISTS drugs (
    drug_id VARCHAR(255),
    drug_code VARCHAR(255),
    drug_name VARCHAR(255),
    shelf_code VARCHAR(255),
    shelf_name VARCHAR(255),
    generic_name VARCHAR(255),
    grp_medicine VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (drug_id)
);

-- Table: families
CREATE TABLE IF NOT EXISTS families (
    family_id VARCHAR(255),
    family_code VARCHAR(255),
    family_name VARCHAR(255),
    PRIMARY KEY (family_id)
);

-- Table: packges
CREATE TABLE IF NOT EXISTS packges (
    package_id VARCHAR(255),
    package_code VARCHAR(255),
    package_name VARCHAR(255),
    PRIMARY KEY (package_id)
);

-- Table: pharmacies
CREATE TABLE IF NOT EXISTS pharmacies (
    pharmacy_id VARCHAR(255),
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    nickname VARCHAR(255),
    owner_code VARCHAR(255),
    owner_fullname VARCHAR(255),
    address VARCHAR(255),
    route_no VARCHAR(255),
    house_no VARCHAR(255),
    phone_no VARCHAR(255),
    nif VARCHAR(255),
    rc VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    log_created_date VARCHAR(255),
    PRIMARY KEY (pharmacy_id)
);

-- Table: provinces
CREATE TABLE IF NOT EXISTS provinces (
    province_id VARCHAR(255),
    province_name VARCHAR(255),
    PRIMARY KEY (province_id)
);

-- Table: shelfs
CREATE TABLE IF NOT EXISTS shelfs (
    shelf_id VARCHAR(255),
    shelf_code VARCHAR(255),
    shelf_name VARCHAR(255),
    PRIMARY KEY (shelf_id)
);

-- Table: suppliers
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id VARCHAR(255),
    supplier_code VARCHAR(255),
    supplier_name VARCHAR(255),
    nickname VARCHAR(255),
    phone_no VARCHAR(255),
    nif VARCHAR(255),
    rc VARCHAR(255),
    address VARCHAR(255),
    route_no VARCHAR(255),
    house_no VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (supplier_id)
);

-- Table: types
CREATE TABLE IF NOT EXISTS types (
    type_id VARCHAR(255),
    type_code VARCHAR(255),
    type_name VARCHAR(255),
    PRIMARY KEY (type_id)
);

-- Table: units
CREATE TABLE IF NOT EXISTS units (
    unit_id VARCHAR(255),
    unit_code VARCHAR(255),
    unit_name VARCHAR(255),
    PRIMARY KEY (unit_id)
);

-- Table: zones
CREATE TABLE IF NOT EXISTS zones (
    zone_id VARCHAR(255),
    commune_id VARCHAR(255),
    zone_name VARCHAR(255),
    PRIMARY KEY (zone_id)
);

