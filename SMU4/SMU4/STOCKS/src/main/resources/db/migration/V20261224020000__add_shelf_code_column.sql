-- MIGRATION: Add shelf_code column to stocks table
-- Date: 2026-12-24
-- Service: STOCKS
-- Description: Separate shelf_code from shelf_name to fix mapping conflict

SET search_path TO public;

-- Add shelf_code column
ALTER TABLE stocks ADD COLUMN IF NOT EXISTS shelf_code VARCHAR(255);

-- Copy existing shelf_name values to shelf_code
UPDATE stocks SET shelf_code = shelf_name WHERE shelf_code IS NULL;

-- Add index for better query performance
CREATE INDEX IF NOT EXISTS idx_stocks_shelf_code ON stocks(shelf_code);
