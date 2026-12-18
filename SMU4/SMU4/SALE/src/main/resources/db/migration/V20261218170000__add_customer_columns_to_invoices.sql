-- Add customer columns to invoices table
ALTER TABLE invoices ADD COLUMN IF NOT EXISTS customer_fullname VARCHAR(255);
ALTER TABLE invoices ADD COLUMN IF NOT EXISTS customer_phone VARCHAR(255);
