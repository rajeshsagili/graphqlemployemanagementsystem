INSERT INTO roles (role_code, role_name, description, created_by, created_date, deleted)
VALUES
    ('ADMIN', 'Administrator', 'Business administrator role for employee assignment.', 'flyway', CURRENT_TIMESTAMP(6), b'0'),
    ('MANAGER', 'Manager', 'Business manager role for employee assignment.', 'flyway', CURRENT_TIMESTAMP(6), b'0'),
    ('EMPLOYEE', 'Employee', 'Default business employee role.', 'flyway', CURRENT_TIMESTAMP(6), b'0');

INSERT INTO app_users (username, email, password, enabled, created_by, created_date, deleted)
VALUES (
    'admin',
    'admin@company.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    b'1',
    'flyway',
    CURRENT_TIMESTAMP(6),
    b'0'
);

INSERT INTO app_user_roles (user_id, role)
SELECT id, 'ADMIN'
FROM app_users
WHERE username = 'admin';
