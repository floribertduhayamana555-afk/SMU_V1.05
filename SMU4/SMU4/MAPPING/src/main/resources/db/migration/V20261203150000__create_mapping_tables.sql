-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-03T15:00:00
-- Schéma: public
-- Nombre de tables: 4

SET search_path TO public;

-- Table: provinces
CREATE TABLE IF NOT EXISTS provinces (
    province_id VARCHAR(255),
    province_name VARCHAR(255),
    PRIMARY KEY (province_id)
);

-- Table: communes
CREATE TABLE IF NOT EXISTS communes (
    commune_id VARCHAR(255),
    province_id VARCHAR(255),
    commune_name VARCHAR(255),
    PRIMARY KEY (commune_id)
);

-- Table: zones
CREATE TABLE IF NOT EXISTS zones (
    zone_id VARCHAR(255),
    commune_id VARCHAR(255),
    zone_name VARCHAR(255),
    PRIMARY KEY (zone_id)
);

-- Table: collines_quarters
CREATE TABLE IF NOT EXISTS collines_quarters (
    colline_quarter_id VARCHAR(255),
    zone_id VARCHAR(255),
    colline_quarter_name VARCHAR(255),
    PRIMARY KEY (colline_quarter_id)
);
