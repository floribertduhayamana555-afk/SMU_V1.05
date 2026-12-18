-- Create operations table
CREATE TABLE IF NOT EXISTS operations (
    operation_id VARCHAR(255) PRIMARY KEY,
    operation_code VARCHAR(255),
    operation_name VARCHAR(255),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    record_date VARCHAR(255),
    pharma_code VARCHAR(255),
    pharma_name VARCHAR(255),
    username VARCHAR(255),
    status VARCHAR(255),
    created_date VARCHAR(255),
    created_at VARCHAR(255),
    created_month VARCHAR(255),
    created_year VARCHAR(255)
);
