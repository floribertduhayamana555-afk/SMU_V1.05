-- Ajout des colonnes pharmacy_code et pharmacy_name à la table bank_account_deposits
-- Date: 2026-12-03T05:46:00

ALTER TABLE bank_account_deposits ADD COLUMN IF NOT EXISTS pharmacy_code VARCHAR(255);
ALTER TABLE bank_account_deposits ADD COLUMN IF NOT EXISTS pharmacy_name VARCHAR(255);
