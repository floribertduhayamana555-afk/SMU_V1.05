-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-14T15:39:26.341318600
-- Schéma: public
-- Nombre de tables: 4

SET search_path TO public;

-- Table: roles
CREATE TABLE IF NOT EXISTS roles (
    role_id VARCHAR(255),
    role_code VARCHAR(255),
    role_name VARCHAR(255),
    description VARCHAR(255),
    permissions VARCHAR(255),
    PRIMARY KEY (role_id)
);

-- Table: blacklisted_tokens
CREATE TABLE IF NOT EXISTS blacklisted_tokens (
    token VARCHAR(255),
    timestamp BIGINT,
    PRIMARY KEY (token)
);

-- Table: logfailed
CREATE TABLE IF NOT EXISTS logfailed (
    logfailed VARCHAR(255),
    logfailed_code VARCHAR(255),
    username VARCHAR(255),
    ip_address VARCHAR(255),
    user_agent VARCHAR(255),
    device_type VARCHAR(255),
    operating_system VARCHAR(255),
    browser VARCHAR(255),
    country VARCHAR(255),
    city VARCHAR(255),
    failure_reason VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    log_updated_date VARCHAR(255),
    PRIMARY KEY (logfailed)
);

-- Table: users
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(255),
    user_code VARCHAR(255),
    username VARCHAR(255),
    fullname VARCHAR(255),
    phone_no VARCHAR(255),
    email VARCHAR(255),
    country_code VARCHAR(255),
    country_name VARCHAR(255),
    province VARCHAR(255),
    commune VARCHAR(255),
    zone VARCHAR(255),
    quarter VARCHAR(255),
    longitude VARCHAR(255),
    latitude VARCHAR(255),
    address_name VARCHAR(255),
    rayon VARCHAR(255),
    status_geo VARCHAR(255),
    pharma_name VARCHAR(255),
    pharma_code VARCHAR(255),
    password VARCHAR(255),
    role_code VARCHAR(255),
    role_name VARCHAR(255),
    status VARCHAR(255),
    image VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    log_updated_date VARCHAR(255),
    PRIMARY KEY (user_id)
);

