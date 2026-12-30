-- ============================================================================
-- 05 - Seed bej_order_db (order-service)
-- Orders, Order Items (snapshot), Status History, Repair Tickets, Daily Stats
-- ============================================================================

USE bej_order_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(36) NOT NULL,
    order_code VARCHAR(30) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    order_type VARCHAR(20) NOT NULL DEFAULT 'SALE',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(20) NOT NULL DEFAULT 'COD',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    customer_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) DEFAULT NULL,
    shipping_address VARCHAR(500) DEFAULT NULL,
    subtotal_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    note TEXT DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_order_code (order_code),
    KEY idx_order_user (user_id),
    KEY idx_order_phone (phone_number),
    KEY idx_order_status (status),
    KEY idx_order_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS order_items (
    id VARCHAR(36) NOT NULL,
    order_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    sku_id VARCHAR(36) NOT NULL,
    sku_code_snapshot VARCHAR(80) DEFAULT NULL,
    product_name_snapshot VARCHAR(255) NOT NULL,
    variant_attributes_snapshot JSON DEFAULT NULL,
    variant_label_snapshot VARCHAR(255) DEFAULT NULL,
    thumbnail_snapshot VARCHAR(500) DEFAULT NULL,
    warranty_months_snapshot INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(15,2) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(15,2) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_order_item_order (order_id),
    KEY idx_order_item_sku (sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS order_status_history (
    id VARCHAR(36) NOT NULL,
    order_id VARCHAR(36) NOT NULL,
    from_status VARCHAR(20) DEFAULT NULL,
    to_status VARCHAR(20) NOT NULL,
    reason VARCHAR(255) DEFAULT NULL,
    changed_by VARCHAR(36) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_history_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_tickets (
    id VARCHAR(36) NOT NULL,
    order_id VARCHAR(36) NOT NULL,
    device_model VARCHAR(150) NOT NULL,
    serial_imei VARCHAR(100) DEFAULT NULL,
    issue_description TEXT DEFAULT NULL,
    diagnosis_note TEXT DEFAULT NULL,
    estimated_cost DECIMAL(15,2) DEFAULT NULL,
    customer_approved BIT(1) NOT NULL DEFAULT b'0',
    assigned_technician_id VARCHAR(36) DEFAULT NULL,
    estimated_completion_at DATETIME(6) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_repair_order (order_id),
    KEY idx_repair_imei (serial_imei)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS daily_revenue_stats (
    stat_date DATE NOT NULL,
    total_orders INT NOT NULL DEFAULT 0,
    sale_orders INT NOT NULL DEFAULT 0,
    repair_orders INT NOT NULL DEFAULT 0,
    total_revenue DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. Seed Sample Orders (user_id matches Customer Keycloak UUID)
INSERT IGNORE INTO orders
    (id, order_code, user_id, order_type, status, payment_method, payment_status, customer_name, phone_number, email, shipping_address, subtotal_amount, discount_amount, total_amount, note, created_at, updated_at)
VALUES
    ('50000000-0000-0000-0000-000000000001', 'ORD-SEED-0001', '11111111-1111-1111-1111-111111111103',
     'SALE', 'COMPLETED', 'BANK_TRANSFER', 'PAID',
     'Lê Minh Anh', '0900000003', 'customer@bej.local', 'Số 18 Duy Tân, Dịch Vọng Hậu, Cầu Giấy, Hà Nội',
     33339000.00, 0.00, 33339000.00, 'Đơn hàng mẫu đã hoàn thành',
     DATE_SUB(NOW(6), INTERVAL 2 DAY), DATE_SUB(NOW(6), INTERVAL 1 DAY)),

    ('50000000-0000-0000-0000-000000000002', 'REP-SEED-0001', '11111111-1111-1111-1111-111111111103',
     'REPAIR', 'PROCESSING', 'COD', 'UNPAID',
     'Lê Minh Anh', '0900000003', 'customer@bej.local', 'Nhận trực tiếp tại cửa hàng',
     4500000.00, 0.00, 4500000.00, 'Khách cần lấy máy trong ngày mai',
     NOW(6), NOW(6));

-- 2. Seed Order Items (snapshots of seeded SKUs)
INSERT IGNORE INTO order_items
    (id, order_id, product_id, sku_id, sku_code_snapshot, product_name_snapshot, variant_attributes_snapshot, variant_label_snapshot, thumbnail_snapshot, warranty_months_snapshot, unit_price, quantity, line_total)
VALUES
    ('51000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001',
     '30000000-0000-0000-0000-000000000001', '31000000-0000-0000-0000-000000000001',
     'IP16PM-TITAN-256', 'iPhone 16 Pro Max', '{"color":"Titan Tự Nhiên","storage":"256GB"}', 'Titan Tự Nhiên - 256GB',
     NULL, 12, 32990000.00, 1, 32990000.00),

    ('51000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000001',
     '30000000-0000-0000-0000-000000000004', '31000000-0000-0000-0000-000000000005',
     'UQ-AIR-WHITE-M', 'Áo Thun Uniqlo AIRism Cotton', '{"color":"Trắng","size":"M"}', 'Trắng - Size M',
     NULL, 0, 349000.00, 1, 349000.00);

-- 3. Seed Order Status History
INSERT IGNORE INTO order_status_history (id, order_id, from_status, to_status, reason, changed_by, created_at) VALUES
    ('52000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', NULL,         'PENDING',    'Khách đặt hàng',            '11111111-1111-1111-1111-111111111103', DATE_SUB(NOW(6), INTERVAL 2 DAY)),
    ('52000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000001', 'PENDING',    'CONFIRMED',  'Đã giữ tồn kho thành công', 'SYSTEM',                               DATE_SUB(NOW(6), INTERVAL 2 DAY)),
    ('52000000-0000-0000-0000-000000000003', '50000000-0000-0000-0000-000000000001', 'CONFIRMED',  'COMPLETED',  'Giao hàng & thanh toán xong','11111111-1111-1111-1111-111111111101', DATE_SUB(NOW(6), INTERVAL 1 DAY)),
    ('52000000-0000-0000-0000-000000000004', '50000000-0000-0000-0000-000000000002', NULL,         'PENDING',    'Tạo phiếu sửa chữa',        '11111111-1111-1111-1111-111111111101', NOW(6)),
    ('52000000-0000-0000-0000-000000000005', '50000000-0000-0000-0000-000000000002', 'PENDING',    'PROCESSING', 'Đã phân công kỹ thuật viên', '11111111-1111-1111-1111-111111111101', NOW(6));

-- 4. Seed Repair Ticket
INSERT IGNORE INTO repair_tickets
    (id, order_id, device_model, serial_imei, issue_description, diagnosis_note, estimated_cost, customer_approved, assigned_technician_id, estimated_completion_at, created_at, updated_at)
VALUES
    ('53000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000002',
     'iPhone 15 Pro 256GB', '356938035643809',
     'Vỡ kính màn hình, liệt cảm ứng nửa dưới',
     'Cần thay cụm màn hình OLED chính hãng, kiểm tra FaceID hoạt động bình thường',
     4500000.00, b'1', '40000000-0000-0000-0000-000000000002',
     DATE_ADD(NOW(6), INTERVAL 1 DAY), NOW(6), NOW(6));

-- 5. Seed Daily Revenue Stats
INSERT IGNORE INTO daily_revenue_stats (stat_date, total_orders, sale_orders, repair_orders, total_revenue, updated_at) VALUES
    (DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 1, 0, 33339000.00, NOW(6));
