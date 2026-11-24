-- Création de la table expenses
CREATE TABLE IF NOT EXISTS expenses (
    expense_id VARCHAR(255) PRIMARY KEY,
    expense_code VARCHAR(255) NOT NULL UNIQUE,
    amount VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    status VARCHAR(50),
    user_fullname VARCHAR(255),
    expense_date VARCHAR(50),
    log_created_at VARCHAR(50),
    log_created_date VARCHAR(50),
    log_created_month VARCHAR(50),
    log_created_year VARCHAR(50)
);

-- Création de la table expense_dets
CREATE TABLE IF NOT EXISTS expense_dets (
    expense_det_id VARCHAR(255) PRIMARY KEY,
    expense_code VARCHAR(255) NOT NULL,
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    expense_det_code VARCHAR(255) NOT NULL UNIQUE,
    expense_det_name VARCHAR(255),
    amount DOUBLE PRECISION,
    price DOUBLE PRECISION,
    quantity DOUBLE PRECISION,
    expense_type_code VARCHAR(255),
    expense_type_name VARCHAR(255),
    expense_date VARCHAR(50),
    status VARCHAR(50),
    user_fullname VARCHAR(255),
    log_created_at VARCHAR(50),
    log_created_date VARCHAR(50),
    log_created_month VARCHAR(50),
    log_created_year VARCHAR(50)
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_expense_code ON expenses(expense_code);
CREATE INDEX IF NOT EXISTS idx_expense_det_code ON expense_dets(expense_det_code);
CREATE INDEX IF NOT EXISTS idx_expense_dets_expense_code ON expense_dets(expense_code);
