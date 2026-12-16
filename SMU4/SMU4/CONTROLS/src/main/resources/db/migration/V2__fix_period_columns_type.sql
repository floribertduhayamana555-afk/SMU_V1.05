-- Migration pour corriger le type des colonnes period_month et period_year
-- Ces colonnes peuvent contenir des chaînes longues (liste de mois/années séparées par des virgules)

ALTER TABLE controls ALTER COLUMN period_month TYPE TEXT;
ALTER TABLE controls ALTER COLUMN period_year TYPE TEXT;
