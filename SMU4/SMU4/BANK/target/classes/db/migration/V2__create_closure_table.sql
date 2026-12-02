-- Création de la table closures
CREATE TABLE IF NOT EXISTS closures (
    closure_id VARCHAR(255) PRIMARY KEY,
    closure_code VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(255),
    amount DOUBLE PRECISION,
    physical_amount DOUBLE PRECISION,
    perte DOUBLE PRECISION,
    excess DOUBLE PRECISION,
    pharmacy_code VARCHAR(255),
    pharmacy_name VARCHAR(255),
    status VARCHAR(50),
    issued_at VARCHAR(50),
    log_created_at VARCHAR(50),
    log_created_date VARCHAR(50),
    log_created_month VARCHAR(50),
    log_created_year VARCHAR(50)
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_closure_code ON closures(closure_code);
CREATE INDEX IF NOT EXISTS idx_closure_pharmacy_code ON closures(pharmacy_code);
CREATE INDEX IF NOT EXISTS idx_closure_username ON closures(username);
CREATE INDEX IF NOT EXISTS idx_closure_log_created_date ON closures(log_created_date);
