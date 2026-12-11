-- =============================================================================
-- FinServe 360 - Synthetic Sample Data Script
-- Note: Demo/placeholder records only. Passwords should be set via DataSeeder
-- or replaced with valid BCrypt hashes locally.
-- =============================================================================

USE customer_db;
INSERT IGNORE INTO roles (id, name) VALUES
(1, 'ROLE_CUSTOMER'),
(2, 'ROLE_AGENT'),
(3, 'ROLE_SUPERVISOR'),
(4, 'ROLE_ADMIN');

INSERT IGNORE INTO departments (id, name, description) VALUES
(1, 'Loans Servicing', 'Personal loans, consumer durable loans, and foreclosure requests'),
(2, 'EMI Card Operations', 'Insta EMI Network Card limits, blocks, and EMI deductions'),
(3, 'Fixed Deposits Desk', 'Fixed deposit interest certificates, renewals, and maturity');

USE product_db;
INSERT IGNORE INTO product_types (id, code, name) VALUES
(1, 'LOAN', 'Loans'),
(2, 'EMI_CARD', 'EMI Network Card'),
(3, 'FD', 'Fixed Deposit');

INSERT IGNORE INTO financial_products (id, product_type_id, product_name, description, active) VALUES
(1, 1, 'Flexi Personal Loan', 'Unsecured personal loan with flexible repayment options', TRUE),
(2, 1, 'Consumer Durable Loan', 'Zero-cost EMI financing for electronics and appliances', TRUE),
(3, 2, 'Insta EMI Network Card', 'Digital pre-approved EMI card for partner stores', TRUE),
(4, 3, 'Cumulative Fixed Deposit', 'High-yield term deposit with flexible tenure', TRUE);

INSERT IGNORE INTO customer_accounts (id, customer_id, product_id, synthetic_account_ref, status, principal_or_limit, outstanding_or_balance) VALUES
(1, 1, 1, 'DEMO-LOAN-1001', 'ACTIVE', 250000.00, 142500.00),
(2, 1, 3, 'DEMO-EMICARD-2001', 'ACTIVE', 150000.00, 32000.00),
(3, 1, 4, 'DEMO-FD-3001', 'ACTIVE', 100000.00, 108200.00);

USE case_db;
INSERT IGNORE INTO service_categories (id, name, department_name, description, active) VALUES
(1, 'Loan Statement & Foreclosure', 'Loans Servicing', 'Repayment schedules, NOC, and foreclosure queries', TRUE),
(2, 'EMI Deduction & Card Dispute', 'EMI Card Operations', 'Duplicate EMI deduction, card block/unblock, limit issues', TRUE),
(3, 'Fixed Deposit & Interest', 'Fixed Deposits Desk', 'FD interest certificate, TDS, and renewal requests', TRUE),
(4, 'General Account Query', 'Loans Servicing', 'Profile updates and general service requests', TRUE);

INSERT IGNORE INTO sla_policies (id, category_id, priority, resolution_minutes, active) VALUES
(1, 1, 'CRITICAL', 240, TRUE),
(2, 1, 'HIGH', 480, TRUE),
(3, 1, 'MEDIUM', 1440, TRUE),
(4, 1, 'LOW', 2880, TRUE),
(5, 2, 'CRITICAL', 240, TRUE),
(6, 2, 'HIGH', 480, TRUE),
(7, 2, 'MEDIUM', 1440, TRUE),
(8, 2, 'LOW', 2880, TRUE),
(9, 3, 'CRITICAL', 240, TRUE),
(10, 3, 'HIGH', 480, TRUE),
(11, 3, 'MEDIUM', 1440, TRUE),
(12, 3, 'LOW', 2880, TRUE),
(13, 4, 'CRITICAL', 240, TRUE),
(14, 4, 'HIGH', 480, TRUE),
(15, 4, 'MEDIUM', 1440, TRUE),
(16, 4, 'LOW', 2880, TRUE);
