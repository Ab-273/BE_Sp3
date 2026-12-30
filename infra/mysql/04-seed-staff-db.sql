-- ============================================================================
-- 04 - Seed bej_staff_db (staff-service)
-- Departments, Employees, Shifts, Schedules, Tasks, Salary Configs (No-FK)
-- ============================================================================

USE bej_staff_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS departments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS employees (
    id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    employee_code VARCHAR(30) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) DEFAULT NULL,
    email VARCHAR(150) DEFAULT NULL,
    identity_card VARCHAR(20) DEFAULT NULL,
    department_id BIGINT DEFAULT NULL,
    job_title VARCHAR(100) DEFAULT NULL,
    hire_date DATE DEFAULT NULL,
    employment_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_emp_user_id (user_id),
    UNIQUE KEY idx_emp_code (employee_code),
    UNIQUE KEY uk_emp_identity_card (identity_card),
    KEY idx_emp_dept (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS shifts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    start_time TIME(6) NOT NULL,
    end_time TIME(6) NOT NULL,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS work_schedules (
    id VARCHAR(36) NOT NULL,
    shift_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    note VARCHAR(255) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_sched_shift_date (shift_id, work_date),
    KEY idx_sched_date (work_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS work_schedule_assignments (
    id VARCHAR(36) NOT NULL,
    schedule_id VARCHAR(36) NOT NULL,
    employee_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ASSIGNED',
    PRIMARY KEY (id),
    UNIQUE KEY idx_assign_sched_emp (schedule_id, employee_id),
    KEY idx_assign_emp (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tasks (
    id VARCHAR(36) NOT NULL,
    schedule_id VARCHAR(36) DEFAULT NULL,
    assigned_employee_id VARCHAR(36) DEFAULT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT DEFAULT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'TODO',
    reference_id VARCHAR(100) DEFAULT NULL,
    due_at DATETIME(6) DEFAULT NULL,
    completed_at DATETIME(6) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_task_sched (schedule_id),
    KEY idx_task_emp (assigned_employee_id),
    KEY idx_task_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS attendances (
    id VARCHAR(36) NOT NULL,
    employee_id VARCHAR(36) NOT NULL,
    schedule_id VARCHAR(36) DEFAULT NULL,
    check_in_at DATETIME(6) DEFAULT NULL,
    check_out_at DATETIME(6) DEFAULT NULL,
    worked_minutes INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ON_TIME',
    PRIMARY KEY (id),
    KEY idx_att_emp (employee_id),
    KEY idx_att_sched (schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS salary_configs (
    id VARCHAR(36) NOT NULL,
    employee_id VARCHAR(36) NOT NULL,
    salary_type VARCHAR(20) NOT NULL DEFAULT 'FIXED',
    base_rate DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    overtime_multiplier DECIMAL(5,2) DEFAULT 1.50,
    holiday_multiplier DECIMAL(5,2) DEFAULT 3.00,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_salary_emp (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. Seed Departments
INSERT IGNORE INTO departments (id, name, description, created_at) VALUES
    (1, 'Quản trị & Điều hành', 'Ban quản lý cửa hàng và vận hành hệ thống', NOW(6)),
    (2, 'Kỹ thuật & Sửa chữa',  'Tiếp nhận, kiểm tra và sửa chữa thiết bị điện tử', NOW(6)),
    (3, 'Bán hàng & CSKH',      'Tư vấn bán hàng, xử lý đơn và chăm sóc khách hàng', NOW(6));

-- 2. Seed Employees (user_id matches Keycloak UUIDs)
INSERT IGNORE INTO employees
    (id, user_id, employee_code, full_name, phone_number, email, identity_card, department_id, job_title, hire_date, employment_status, created_at, updated_at)
VALUES
    ('40000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111101', 'EMP-0001',
     'Nguyễn Quản Trị', '0900000001', 'admin@bej.local', '001090000001', 1, 'Quản lý cửa hàng', '2024-01-01', 'ACTIVE', NOW(6), NOW(6)),
    ('40000000-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111102', 'EMP-0002',
     'Trần Kỹ Thuật',   '0900000002', 'staff@bej.local', '001095000002', 2, 'Kỹ thuật viên sửa chữa', '2024-06-01', 'ACTIVE', NOW(6), NOW(6));

-- 3. Seed Shifts
INSERT IGNORE INTO shifts (id, name, start_time, end_time, is_active) VALUES
    (1, 'Ca Sáng',  '08:00:00.000000', '12:00:00.000000', b'1'),
    (2, 'Ca Chiều', '13:30:00.000000', '17:30:00.000000', b'1'),
    (3, 'Ca Tối',   '18:00:00.000000', '21:30:00.000000', b'1');

-- 4. Seed Work Schedules & Assignments for today
INSERT IGNORE INTO work_schedules (id, shift_id, work_date, note, created_at) VALUES
    ('41000000-0000-0000-0000-000000000001', 1, CURDATE(), 'Ca sáng trực quầy & kỹ thuật', NOW(6)),
    ('41000000-0000-0000-0000-000000000002', 2, CURDATE(), 'Ca chiều trực sửa chữa', NOW(6));

INSERT IGNORE INTO work_schedule_assignments (id, schedule_id, employee_id, status) VALUES
    ('42000000-0000-0000-0000-000000000001', '41000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', 'CONFIRMED'),
    ('42000000-0000-0000-0000-000000000002', '41000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000002', 'CONFIRMED'),
    ('42000000-0000-0000-0000-000000000003', '41000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', 'ASSIGNED');

-- 5. Seed Salary Configs
INSERT IGNORE INTO salary_configs (id, employee_id, salary_type, base_rate, overtime_multiplier, holiday_multiplier, updated_at) VALUES
    ('43000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', 'FIXED', 18000000.00, 1.50, 3.00, NOW(6)),
    ('43000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', 'FIXED', 12000000.00, 1.50, 3.00, NOW(6));

-- 6. Seed Sample Tasks (linked to seeded repair ticket)
INSERT IGNORE INTO tasks
    (id, schedule_id, assigned_employee_id, title, description, priority, status, reference_id, due_at, completed_at, created_at, updated_at)
VALUES
    ('44000000-0000-0000-0000-000000000001', '41000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000002',
     'Sửa chữa: iPhone 15 Pro - Thay màn hình',
     'Kiểm tra cảm ứng và thay màn hình chính hãng cho phiếu sửa chữa mẫu.',
     'HIGH', 'IN_PROGRESS', '53000000-0000-0000-0000-000000000001',
     DATE_ADD(NOW(6), INTERVAL 1 DAY), NULL, NOW(6), NOW(6)),
    ('44000000-0000-0000-0000-000000000002', '41000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001',
     'Kiểm kê tồn kho đầu ngày',
     'Đối chiếu tồn kho nhóm sản phẩm điện thoại và gia dụng.',
     'MEDIUM', 'DONE', 'INIT-CHECK',
     NOW(6), NOW(6), NOW(6), NOW(6));
