-- ChurnSense MySQL Schema Initialization Script
CREATE DATABASE IF NOT EXISTS churnsense_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE churnsense_db;

-- 1. Customers Table (Module 1, 2, 3)
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL UNIQUE,
    customer_name VARCHAR(255) NOT NULL,
    gender VARCHAR(16),
    senior_citizen VARCHAR(8),
    partner VARCHAR(8),
    dependents VARCHAR(8),
    tenure INT,
    phone_service VARCHAR(16),
    multiple_lines VARCHAR(32),
    internet_service VARCHAR(32),
    online_security VARCHAR(32),
    online_backup VARCHAR(32),
    device_protection VARCHAR(32),
    tech_support VARCHAR(32),
    streamingtv VARCHAR(32),
    streaming_movies VARCHAR(32),
    contract VARCHAR(32),
    paperless_billing VARCHAR(8),
    payment_method VARCHAR(64),
    monthly_charges DOUBLE,
    total_charges DOUBLE,
    complaints INT DEFAULT 0,
    churn VARCHAR(8),
    predicted_churn VARCHAR(8),
    churn_probability DOUBLE,
    risk_level VARCHAR(16),
    algorithm_used VARCHAR(64),
    predicted_at DATETIME,
    risk_factors_explanation TEXT,
    retention_recommendation TEXT,
    created_at DATETIME,
    updated_at DATETIME
);

-- 2. Model Metrics Table (Module 2 Benchmark Evaluation)
CREATE TABLE IF NOT EXISTS model_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    algorithm_name VARCHAR(64) NOT NULL UNIQUE,
    accuracy DOUBLE,
    precision_score DOUBLE,
    recall_score DOUBLE,
    f1_score DOUBLE,
    roc_area DOUBLE,
    training_time_ms BIGINT,
    total_instances INT,
    correctly_classified INT,
    incorrectly_classified INT,
    true_positive BIGINT,
    false_positive BIGINT,
    true_negative BIGINT,
    false_negative BIGINT,
    evaluation_method VARCHAR(128),
    model_summary TEXT,
    trained_at DATETIME
);

-- 3. Retention Actions Table (Module 3 Action Logging)
CREATE TABLE IF NOT EXISTS retention_actions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL,
    customer_name VARCHAR(255),
    risk_level VARCHAR(16),
    churn_probability DOUBLE,
    retention_strategy VARCHAR(255),
    discount_offer VARCHAR(255),
    loyalty_benefit VARCHAR(255),
    priority_support VARCHAR(255),
    status VARCHAR(32) DEFAULT 'RECOMMENDED',
    agent_notes TEXT,
    created_at DATETIME,
    actioned_at DATETIME
);
