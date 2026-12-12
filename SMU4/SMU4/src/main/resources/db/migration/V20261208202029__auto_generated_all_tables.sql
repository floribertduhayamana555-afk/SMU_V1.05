-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)
-- Date: 2026-12-08T20:20:29.839779200
-- Schéma: public
-- Nombre de tables: 9

SET search_path TO public;

-- Table: bank_accounts
CREATE TABLE IF NOT EXISTS bank_accounts (
    bank_account_id VARCHAR(255),
    bank_account_code VARCHAR(255),
    bank_name VARCHAR(255),
    account_no VARCHAR(255),
    address VARCHAR(255),
    owner_fullname VARCHAR(255),
    amount DOUBLE PRECISION,
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (bank_account_id)
);

-- Table: bank_account_deposits
CREATE TABLE IF NOT EXISTS bank_account_deposits (
    bank_account_deposit_id VARCHAR(255),
    bank_account_deposit_code VARCHAR(255),
    motif VARCHAR(255),
    account_no VARCHAR(255),
    owner_fullname VARCHAR(255),
    amount DOUBLE PRECISION,
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    username VARCHAR(255),
    transaction_no VARCHAR(255),
    issued_at VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (bank_account_deposit_id)
);

-- Table: bank_account_withdraws
CREATE TABLE IF NOT EXISTS bank_account_withdraws (
    bank_account_deposit_id VARCHAR(255),
    bank_account_deposit_code VARCHAR(255),
    motif VARCHAR(255),
    account_no VARCHAR(255),
    owner_fullname VARCHAR(255),
    amount DOUBLE PRECISION,
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    username VARCHAR(255),
    transaction_no VARCHAR(255),
    issued_at VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (bank_account_deposit_id)
);

-- Table: closures
CREATE TABLE IF NOT EXISTS closures (
    closure_id VARCHAR(255),
    closure_code VARCHAR(255),
    username VARCHAR(255),
    amount DOUBLE PRECISION,
    physical_amount DOUBLE PRECISION,
    perte DOUBLE PRECISION,
    excess DOUBLE PRECISION,
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    status VARCHAR(255),
    issued_at VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (closure_id)
);

-- Table: crashes
CREATE TABLE IF NOT EXISTS crashes (
    crash_id VARCHAR(255),
    crash_code VARCHAR(255),
    amount DOUBLE PRECISION,
    username VARCHAR(255),
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    motif VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (crash_id)
);

-- Table: expenses
CREATE TABLE IF NOT EXISTS expenses (
    expense_id VARCHAR(255),
    expense_code VARCHAR(255),
    amount VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    status VARCHAR(255),
    username VARCHAR(255),
    expense_date VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (expense_id)
);

-- Table: expense_dets
CREATE TABLE IF NOT EXISTS expense_dets (
    expense_det_id VARCHAR(255),
    expense_code VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    expense_det_code VARCHAR(255),
    expense_det_name VARCHAR(255),
    amount DOUBLE PRECISION,
    price DOUBLE PRECISION,
    quantity DOUBLE PRECISION,
    expense_type_code VARCHAR(255),
    expense_type_name VARCHAR(255),
    expense_date VARCHAR(255),
    status VARCHAR(255),
    username VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (expense_det_id)
);

-- Table: obrs
CREATE TABLE IF NOT EXISTS obrs (
    obr_id VARCHAR(255),
    obr_code VARCHAR(255),
    collector_fullname VARCHAR(255),
    amount VARCHAR(255),
    account_obr VARCHAR(255),
    period VARCHAR(255),
    nif VARCHAR(255),
    owner VARCHAR(255),
    status VARCHAR(255),
    user_fullname VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    log_created_date VARCHAR(255),
    PRIMARY KEY (obr_id)
);

-- Table: obr_items
CREATE TABLE IF NOT EXISTS obr_items (
    item_id VARCHAR(255),
    obr_id VARCHAR(255),
    item_designation VARCHAR(255),
    item_code VARCHAR(255),
    item_quantity NUMERIC(19,2),
    item_price NUMERIC(19,2),
    item_ct NUMERIC(19,2),
    item_tl NUMERIC(19,2),
    item_price_nvat NUMERIC(19,2),
    vat_rate NUMERIC(19,2),
    vat NUMERIC(19,2),
    item_price_wvat NUMERIC(19,2),
    item_total_amount NUMERIC(19,2),
    PRIMARY KEY (item_id)
);

