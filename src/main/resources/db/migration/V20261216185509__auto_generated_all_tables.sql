-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL) - CONTROLS
-- Date: 2026-12-16T18:55:09.530009600
-- Schéma: public
-- Nombre de tables: 1

SET search_path TO public;

-- Table: controls
CREATE TABLE IF NOT EXISTS controls (
    control_id VARCHAR(255),
    control_code VARCHAR(255),
    control_name VARCHAR(255),
    control_type VARCHAR(255),
    control_status VARCHAR(255),
    period_month VARCHAR(255),
    period_year VARCHAR(255),
    period_start VARCHAR(255),
    period_end VARCHAR(255),
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    department_code VARCHAR(255),
    department_name VARCHAR(255),
    user_code VARCHAR(255),
    user_name VARCHAR(255),
    total_purchase_amount DOUBLE PRECISION,
    total_purchase_count DOUBLE PRECISION,
    total_purchase_paid DOUBLE PRECISION,
    total_purchase_due DOUBLE PRECISION,
    total_sale_amount DOUBLE PRECISION,
    total_sale_count DOUBLE PRECISION,
    total_sale_paid DOUBLE PRECISION,
    total_sale_due DOUBLE PRECISION,
    total_stock_value DOUBLE PRECISION,
    total_stock_quantity DOUBLE PRECISION,
    stock_alert_count DOUBLE PRECISION,
    expired_drug_count DOUBLE PRECISION,
    near_expiry_drug_count DOUBLE PRECISION,
    total_expense_amount DOUBLE PRECISION,
    total_expense_qty DOUBLE PRECISION,
    total_deposit_amount DOUBLE PRECISION,
    total_withdraw_amount DOUBLE PRECISION,
    cash_balance DOUBLE PRECISION,
    bank_balance DOUBLE PRECISION,
    gross_margin DOUBLE PRECISION,
    net_result DOUBLE PRECISION,
    loss_amount DOUBLE PRECISION,
    incident_count DOUBLE PRECISION,
    crash_count DOUBLE PRECISION,
    control_date VARCHAR(255),
    validated_by VARCHAR(255),
    validated_at VARCHAR(255),
    observation VARCHAR(255),
    status VARCHAR(255),
    log_created_at VARCHAR(255),
    log_created_date VARCHAR(255),
    log_created_month VARCHAR(255),
    log_created_year VARCHAR(255),
    PRIMARY KEY (control_id)
);

