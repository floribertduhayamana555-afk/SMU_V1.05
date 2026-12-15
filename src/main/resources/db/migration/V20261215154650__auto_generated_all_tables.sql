-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-15T15:46:50.020179100
-- Schéma: public
-- Nombre de tables: 4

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

-- Table: provinces
CREATE TABLE IF NOT EXISTS provinces (
    province_id VARCHAR(255),
    province_name VARCHAR(255),
    PRIMARY KEY (province_id)
);

-- Table: zones
CREATE TABLE IF NOT EXISTS zones (
    zone_id VARCHAR(255),
    commune_id VARCHAR(255),
    zone_name VARCHAR(255),
    PRIMARY KEY (zone_id)
);

