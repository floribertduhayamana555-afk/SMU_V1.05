-- Fix period_month and period_year column types to support comma-separated values
SET search_path TO public;

ALTER TABLE controls 
    ALTER COLUMN period_month TYPE VARCHAR(1000),
    ALTER COLUMN period_year TYPE VARCHAR(1000);
