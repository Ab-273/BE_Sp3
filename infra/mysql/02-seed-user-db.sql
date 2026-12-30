-- ============================================================================
-- 02 - Seed bej_user_db (user-service)
-- No-FK / No-JOIN schema matching JPA entities + seeded Keycloak user UUIDs
-- ============================================================================

USE bej_user_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS user_profiles (
    id VARCHAR(36) NOT NULL,
    keycloak_id VARCHAR(36) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) DEFAULT NULL,
    full_name VARCHAR(150) DEFAULT NULL,
    dob DATE DEFAULT NULL,
    gender VARCHAR(10) DEFAULT NULL,
    avatar_url VARCHAR(500) DEFAULT NULL,
    account_type VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_user_keycloak_id (keycloak_id),
    UNIQUE KEY idx_user_phone (phone_number),
    UNIQUE KEY idx_user_email (email),
    KEY idx_user_account_type (account_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS user_addresses (
    id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    recipient_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    province VARCHAR(100) DEFAULT NULL,
    district VARCHAR(100) DEFAULT NULL,
    ward VARCHAR(100) DEFAULT NULL,
    street_detail VARCHAR(255) NOT NULL,
    is_default BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_address_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed User Profiles (keycloak_id matches infra/keycloak/realm-export.json)
INSERT IGNORE INTO user_profiles
    (id, keycloak_id, phone_number, email, full_name, dob, gender, avatar_url, account_type, status, created_at, updated_at)
VALUES
    ('20000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111101', '0900000001', 'admin@bej.local',    'Nguyễn Quản Trị',  '1990-01-15', 'MALE',   NULL, 'EMPLOYEE', 'ACTIVE', NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111102', '0900000002', 'staff@bej.local',    'Trần Kỹ Thuật',    '1995-05-20', 'MALE',   NULL, 'EMPLOYEE', 'ACTIVE', NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111103', '0900000003', 'customer@bej.local', 'Lê Minh Anh',      '1998-08-10', 'FEMALE', NULL, 'CUSTOMER', 'ACTIVE', NOW(6), NOW(6));

-- Seed User Addresses (user_id references user_profiles.id, No FK)
INSERT IGNORE INTO user_addresses
    (id, user_id, recipient_name, phone_number, province, district, ward, street_detail, is_default, created_at, updated_at)
VALUES
    ('21000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000003', 'Lê Minh Anh', '0900000003', 'Hà Nội',        'Cầu Giấy',    'Dịch Vọng Hậu', 'Số 18 Duy Tân',        b'1', NOW(6), NOW(6)),
    ('21000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000003', 'Lê Minh Anh', '0900000003', 'TP. Hồ Chí Minh', 'Quận 1',    'Bến Nghé',      'Số 45 Lê Lợi',         b'0', NOW(6), NOW(6)),
    ('21000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000001', 'Nguyễn Quản Trị', '0900000001', 'Hà Nội',   'Đống Đa',     'Láng Hạ',       'Số 88 Láng Hạ',        b'1', NOW(6), NOW(6));
