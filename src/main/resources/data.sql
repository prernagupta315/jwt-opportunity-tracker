-- Seed users so you can log in immediately after startup.
-- Passwords are BCrypt hashes of "Password@123" (strength 10).
--   Username: manager  / Password: Password@123 / Role: SALES_MANAGER
--   Username: rep      / Password: Password@123 / Role: SALES_REP
-- Never commit real passwords or seed prod databases this way.

MERGE INTO users (id, username, email, password, role, enabled)
KEY (username) VALUES
    (1, 'manager', 'manager@aspire.local',
     '$2a$10$K4L6RhXlWZ/JQyGyMHNNzeUUmMENxADYnfyDF3OjbHiXCVCzTFqi.',
     'SALES_MANAGER', TRUE),
    (2, 'rep',     'rep@aspire.local',
     '$2a$10$K4L6RhXlWZ/JQyGyMHNNzeUUmMENxADYnfyDF3OjbHiXCVCzTFqi.',
     'SALES_REP', TRUE);

MERGE INTO opportunities
    (id, name, account_name, stage, amount, owner_username, created_at)
KEY (id) VALUES
    (1, 'Acme Corp - Renewal', 'Acme Corp', 'QUALIFICATION', 45000.00,
     'manager', CURRENT_TIMESTAMP),
    (2, 'Globex - Expansion',  'Globex',    'PROPOSAL',      120000.00,
     'rep',     CURRENT_TIMESTAMP);
