CREATE TABLE addresses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    house_number VARCHAR(50) NOT NULL,
    street VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    INDEX idx_address_city (city),
    INDEX idx_address_zip_code (zip_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE departments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    department_code VARCHAR(30) NOT NULL,
    department_name VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_department_code UNIQUE (department_code),
    INDEX idx_department_name (department_name),
    INDEX idx_department_location (location)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE projects (
    id BIGINT NOT NULL AUTO_INCREMENT,
    project_code VARCHAR(30) NOT NULL,
    project_name VARCHAR(150) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    budget DECIMAL(15,2) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_project_code UNIQUE (project_code),
    CONSTRAINT chk_project_budget_positive CHECK (budget > 0),
    CONSTRAINT chk_project_dates CHECK (end_date IS NULL OR end_date >= start_date),
    INDEX idx_project_name (project_name),
    INDEX idx_project_dates (start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(30) NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_role_code UNIQUE (role_code),
    INDEX idx_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(30) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    salary DECIMAL(15,2) NOT NULL,
    joining_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    department_id BIGINT NOT NULL,
    address_id BIGINT NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT uk_employee_address UNIQUE (address_id),
    CONSTRAINT chk_employee_salary_positive CHECK (salary > 0),
    CONSTRAINT chk_employee_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'TERMINATED')),
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT fk_employee_address FOREIGN KEY (address_id) REFERENCES addresses (id),
    INDEX idx_employee_department (department_id),
    INDEX idx_employee_status (status),
    INDEX idx_employee_joining_date (joining_date),
    INDEX idx_employee_name (last_name, first_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employee_projects (
    employee_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    PRIMARY KEY (employee_id, project_id),
    CONSTRAINT uk_employee_project UNIQUE (employee_id, project_id),
    CONSTRAINT fk_employee_project_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT fk_employee_project_project FOREIGN KEY (project_id) REFERENCES projects (id),
    INDEX idx_employee_projects_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employee_roles (
    employee_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (employee_id, role_id),
    CONSTRAINT uk_employee_role UNIQUE (employee_id, role_id),
    CONSTRAINT fk_employee_role_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT fk_employee_role_role FOREIGN KEY (role_id) REFERENCES roles (id),
    INDEX idx_employee_roles_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BIT(1) NOT NULL DEFAULT b'1',
    created_by VARCHAR(100) NOT NULL,
    created_date DATETIME(6) NOT NULL,
    updated_by VARCHAR(100),
    updated_date DATETIME(6),
    deleted BIT(1) NOT NULL DEFAULT b'0',
    deleted_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_app_user_username UNIQUE (username),
    CONSTRAINT uk_app_user_email UNIQUE (email),
    INDEX idx_app_user_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE app_user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_app_user_role_user FOREIGN KEY (user_id) REFERENCES app_users (id),
    CONSTRAINT chk_app_user_role CHECK (role IN ('ADMIN', 'MANAGER', 'EMPLOYEE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
