-- ============================================================================
-- Rajat Bajar - Supermarket Inventory & POS Management System
-- Schema Migration & Recruiter Demo Accounts Seeding (MySQL 8 Compatible)
-- Safe Migration: Preserves all existing products, categories, sales & records!
-- ============================================================================

USE rajat_bajar;

-- 1. Idempotent Schema Upgrade for 'admins' table using a stored procedure
DELIMITER $$
DROP PROCEDURE IF EXISTS upgrade_rajat_bajar_admins $$
CREATE PROCEDURE upgrade_rajat_bajar_admins()
BEGIN
    -- Add 'email' column if missing
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'email'
    ) THEN
        ALTER TABLE admins ADD COLUMN email VARCHAR(100) UNIQUE AFTER full_name;
    END IF;

    -- Add 'phone' column if missing
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'phone'
    ) THEN
        ALTER TABLE admins ADD COLUMN phone VARCHAR(20) UNIQUE AFTER email;
    END IF;

    -- Add 'role' column if missing (SUPER_ADMIN or CASHIER)
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'role'
    ) THEN
        ALTER TABLE admins ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'CASHIER' AFTER phone;
    END IF;

    -- Add 'status' column if missing
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'status'
    ) THEN
        ALTER TABLE admins ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' AFTER role;
    END IF;

    -- Add 'created_at' column if missing
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'created_at'
    ) THEN
        ALTER TABLE admins ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP AFTER status;
    END IF;

    -- Add 'last_login' column if missing
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admins' AND COLUMN_NAME = 'last_login'
    ) THEN
        ALTER TABLE admins ADD COLUMN last_login TIMESTAMP NULL AFTER created_at;
    END IF;
END $$
DELIMITER ;

CALL upgrade_rajat_bajar_admins();
DROP PROCEDURE IF EXISTS upgrade_rajat_bajar_admins;

-- 2. Update existing legacy 'admin' account to SUPER_ADMIN role with default email
UPDATE admins 
SET role = 'SUPER_ADMIN', 
    status = 'ACTIVE', 
    email = COALESCE(email, 'admin@rajatbajar.com') 
WHERE username = 'admin';

-- Map any previous 'ADMIN' roles to 'CASHIER' (excluding root admin)
UPDATE admins
SET role = 'CASHIER'
WHERE role = 'ADMIN' AND username != 'admin';

-- 3. Seed Recruiter & Evaluator Demo Accounts (BCrypt Encrypted)
-- Super Admin Demo: demo.admin@rajatbajar.com / DemoAdmin@123
INSERT INTO admins (username, password_hash, full_name, email, phone, role, status)
VALUES ('demo_admin', '$2a$10$UNbMQR8uCYSCNjo1OJFBaeP6Y2gRY58lzZXNLPUaMC93yru/T3gKu', 'Demo Super Admin', 'demo.admin@rajatbajar.com', '9800000001', 'SUPER_ADMIN', 'ACTIVE')
ON DUPLICATE KEY UPDATE 
    password_hash = '$2a$10$UNbMQR8uCYSCNjo1OJFBaeP6Y2gRY58lzZXNLPUaMC93yru/T3gKu',
    role = 'SUPER_ADMIN',
    status = 'ACTIVE';

-- Cashier Demo: demo.cashier@rajatbajar.com / DemoCashier@123
INSERT INTO admins (username, password_hash, full_name, email, phone, role, status)
VALUES ('demo_cashier', '$2a$10$d3Q5f4vwreJk8GsJhXB0U.26s7m3YxrKLtuhPfBiY8DVRDDfvedpO', 'Demo Cashier Staff', 'demo.cashier@rajatbajar.com', '9800000002', 'CASHIER', 'ACTIVE')
ON DUPLICATE KEY UPDATE 
    password_hash = '$2a$10$d3Q5f4vwreJk8GsJhXB0U.26s7m3YxrKLtuhPfBiY8DVRDDfvedpO',
    role = 'CASHIER',
    status = 'ACTIVE';

-- 4. Create 'system_settings' table for SUPER_ADMIN system control
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value TEXT,
    setting_group VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    description VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT,
    FOREIGN KEY (updated_by) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Insert default system settings
INSERT IGNORE INTO system_settings (setting_key, setting_value, setting_group, description) VALUES
('store_name', 'Rajat Bajar Supermarket', 'GENERAL', 'Official Supermarket Business Name'),
('store_address', 'Main Road, Market Yard, Central Plaza', 'GENERAL', 'Store Physical Address for Invoices'),
('store_phone', '9876543210', 'GENERAL', 'Store Contact Phone Number'),
('store_email', 'contact@rajatbajar.com', 'GENERAL', 'Store Support Email Address'),
('store_gst_number', '27AABCR1234F1Z5', 'FINANCIAL', 'Store GSTIN Number for Invoices'),
('default_gst_rate', '18.0', 'FINANCIAL', 'Default GST tax rate percentage'),
('currency_symbol', '₹', 'FINANCIAL', 'Store currency symbol'),
('session_timeout_minutes', '30', 'SECURITY', 'User session inactivity timeout in minutes'),
('password_min_length', '6', 'SECURITY', 'Minimum password length required');
