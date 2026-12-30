-- ============================================================================
-- 03 - Seed bej_product_db (product-service)
-- Multi-category dynamic attributes + SKUs + Inventory (No-FK / No-JOIN)
-- ============================================================================

USE bej_product_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parent_id BIGINT DEFAULT NULL,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    code VARCHAR(50) DEFAULT NULL,
    level INT NOT NULL DEFAULT 0,
    path VARCHAR(255) DEFAULT NULL,
    icon_url VARCHAR(500) DEFAULT NULL,
    supports_repair BIT(1) NOT NULL DEFAULT b'0',
    default_warranty_months INT NOT NULL DEFAULT 0,
    default_return_days INT NOT NULL DEFAULT 7,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_cat_slug (slug),
    UNIQUE KEY uk_cat_code (code),
    KEY idx_cat_parent (parent_id),
    KEY idx_cat_path (path)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS brands (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    logo_url VARCHAR(500) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_brand_name (name),
    UNIQUE KEY idx_brand_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS attribute_definitions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    data_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    allowed_values_json JSON DEFAULT NULL,
    is_variant_axis BIT(1) NOT NULL DEFAULT b'0',
    is_filterable BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_attr_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS category_attributes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    attribute_id BIGINT NOT NULL,
    is_required BIT(1) NOT NULL DEFAULT b'0',
    sort_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_cat_attr_cat (category_id),
    UNIQUE KEY idx_cat_attr_unique (category_id, attribute_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS products (
    id VARCHAR(36) NOT NULL,
    category_id BIGINT NOT NULL,
    category_path VARCHAR(255) DEFAULT NULL,
    brand_id BIGINT DEFAULT NULL,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    product_code VARCHAR(50) DEFAULT NULL,
    product_type VARCHAR(30) NOT NULL DEFAULT 'PHYSICAL',
    description TEXT DEFAULT NULL,
    specs_json JSON DEFAULT NULL,
    thumbnail_key VARCHAR(500) DEFAULT NULL,
    warranty_months INT NOT NULL DEFAULT 0,
    return_days INT NOT NULL DEFAULT 7,
    supports_repair BIT(1) NOT NULL DEFAULT b'0',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_prod_slug (slug),
    UNIQUE KEY uk_prod_code (product_code),
    KEY idx_prod_cat (category_id),
    KEY idx_prod_cat_path (category_path),
    KEY idx_prod_brand (brand_id),
    KEY idx_prod_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS product_skus (
    id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    sku_code VARCHAR(80) NOT NULL,
    variant_attributes_json JSON DEFAULT NULL,
    variant_label VARCHAR(255) DEFAULT NULL,
    thumbnail_key VARCHAR(500) DEFAULT NULL,
    cost_price DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    original_price DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    selling_price DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    weight_grams INT NOT NULL DEFAULT 0,
    stock_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    sold_quantity INT NOT NULL DEFAULT 0,
    min_stock_alert INT NOT NULL DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT DEFAULT 0,
    created_at DATETIME(6) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_sku_code (sku_code),
    KEY idx_sku_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS product_images (
    id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    sku_id VARCHAR(36) DEFAULT NULL,
    object_key VARCHAR(500) NOT NULL,
    image_type VARCHAR(20) NOT NULL DEFAULT 'GALLERY',
    sort_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_img_product (product_id),
    KEY idx_img_sku (sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS inventory_transactions (
    id VARCHAR(36) NOT NULL,
    sku_id VARCHAR(36) NOT NULL,
    type VARCHAR(20) NOT NULL,
    quantity_change INT NOT NULL,
    unit_cost DECIMAL(15,2) DEFAULT NULL,
    reference_id VARCHAR(100) DEFAULT NULL,
    note VARCHAR(255) DEFAULT NULL,
    created_by VARCHAR(36) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_inv_tx_sku (sku_id),
    KEY idx_inv_tx_ref (reference_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS stock_reservations (
    id VARCHAR(36) NOT NULL,
    order_id VARCHAR(36) NOT NULL,
    sku_id VARCHAR(36) NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED',
    created_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY idx_res_order_sku (order_id, sku_id),
    KEY idx_res_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. Seed Categories (Multi-level tree: Electronics, Fashion, Home Appliances)
INSERT IGNORE INTO categories
    (id, parent_id, name, slug, code, level, path, icon_url, supports_repair, default_warranty_months, default_return_days, sort_order, status, created_at, updated_at)
VALUES
    (1, NULL, 'Thiết bị điện tử',   'thiet-bi-dien-tu',   'CAT-ELEC',     0, '/1/',    NULL, b'1', 12, 7,  1, 'ACTIVE', NOW(6), NOW(6)),
    (2, 1,    'Điện thoại',         'dien-thoai',         'CAT-PHONE',    1, '/1/2/',  NULL, b'1', 12, 7,  1, 'ACTIVE', NOW(6), NOW(6)),
    (3, 1,    'Laptop',             'laptop',             'CAT-LAPTOP',   1, '/1/3/',  NULL, b'1', 24, 7,  2, 'ACTIVE', NOW(6), NOW(6)),
    (4, NULL, 'Thời trang',         'thoi-trang',         'CAT-FASHION',  0, '/4/',    NULL, b'0', 0,  14, 2, 'ACTIVE', NOW(6), NOW(6)),
    (5, 4,    'Áo thun',            'ao-thun',            'CAT-TSHIRT',   1, '/4/5/',  NULL, b'0', 0,  14, 1, 'ACTIVE', NOW(6), NOW(6)),
    (6, 4,    'Giày thể thao',      'giay-the-thao',      'CAT-SNEAKER',  1, '/4/6/',  NULL, b'0', 0,  14, 2, 'ACTIVE', NOW(6), NOW(6)),
    (7, NULL, 'Đồ gia dụng',        'do-gia-dung',        'CAT-HOME',     0, '/7/',    NULL, b'1', 24, 7,  3, 'ACTIVE', NOW(6), NOW(6)),
    (8, 7,    'Thiết bị nhà bếp',   'thiet-bi-nha-bep',   'CAT-KITCHEN',  1, '/7/8/',  NULL, b'1', 24, 7,  1, 'ACTIVE', NOW(6), NOW(6));

-- 2. Seed Brands
INSERT IGNORE INTO brands (id, name, slug, logo_url, created_at) VALUES
    (1, 'Apple',   'apple',   NULL, NOW(6)),
    (2, 'Samsung', 'samsung', NULL, NOW(6)),
    (3, 'Dell',    'dell',    NULL, NOW(6)),
    (4, 'Uniqlo',  'uniqlo',  NULL, NOW(6)),
    (5, 'Nike',    'nike',    NULL, NOW(6)),
    (6, 'Philips', 'philips', NULL, NOW(6));

-- 3. Seed Attribute Definitions
INSERT IGNORE INTO attribute_definitions
    (id, code, name, data_type, allowed_values_json, is_variant_axis, is_filterable, created_at)
VALUES
    (1, 'color',    'Màu sắc',    'COLOR',  '["Titan Tự Nhiên","Titan Đen","Xanh Dương","Trắng","Đen"]', b'1', b'1', NOW(6)),
    (2, 'storage',  'Bộ nhớ',     'SELECT', '["128GB","256GB","512GB","1TB"]',                            b'1', b'1', NOW(6)),
    (3, 'ram',      'RAM',        'SELECT', '["8GB","16GB","32GB"]',                                      b'1', b'1', NOW(6)),
    (4, 'size',     'Kích cỡ',    'SELECT', '["S","M","L","XL","40","41","42","43"]',                     b'1', b'1', NOW(6)),
    (5, 'capacity', 'Dung tích',  'SELECT', '["4.1L","6.2L","7.3L"]',                                     b'1', b'1', NOW(6));

-- 4. Map Attributes to Categories
INSERT IGNORE INTO category_attributes (id, category_id, attribute_id, is_required, sort_order) VALUES
    (1, 2, 1, b'1', 1), -- Phone: color
    (2, 2, 2, b'1', 2), -- Phone: storage
    (3, 3, 1, b'1', 1), -- Laptop: color
    (4, 3, 3, b'1', 2), -- Laptop: ram
    (5, 3, 2, b'1', 3), -- Laptop: storage
    (6, 5, 1, b'1', 1), -- T-Shirt: color
    (7, 5, 4, b'1', 2), -- T-Shirt: size
    (8, 6, 1, b'1', 1), -- Sneaker: color
    (9, 6, 4, b'1', 2), -- Sneaker: size
    (10, 8, 1, b'0', 1), -- Kitchen: color
    (11, 8, 5, b'1', 2); -- Kitchen: capacity

-- 5. Seed Products (multi-category)
INSERT IGNORE INTO products
    (id, category_id, category_path, brand_id, name, slug, product_code, product_type, description, specs_json, thumbnail_key, warranty_months, return_days, supports_repair, status, created_at, updated_at)
VALUES
    ('30000000-0000-0000-0000-000000000001', 2, '/1/2/', 1,
     'iPhone 16 Pro Max', 'iphone-16-pro-max', 'PRD-IP16PM', 'ELECTRONICS',
     'iPhone 16 Pro Max màn hình Super Retina XDR 6.9 inch, chip A18 Pro, khung viền Titan.',
     '{"screen":"6.9 inch OLED 120Hz","chip":"Apple A18 Pro","battery":"4685 mAh","camera":"48MP Fusion"}',
     NULL, 12, 7, b'1', 'ACTIVE', NOW(6), NOW(6)),

    ('30000000-0000-0000-0000-000000000002', 2, '/1/2/', 2,
     'Samsung Galaxy S24 Ultra', 'samsung-galaxy-s24-ultra', 'PRD-S24U', 'ELECTRONICS',
     'Galaxy S24 Ultra tích hợp Galaxy AI, bút S-Pen, camera zoom quang 5x 200MP.',
     '{"screen":"6.8 inch Dynamic AMOLED 2X","chip":"Snapdragon 8 Gen 3","battery":"5000 mAh"}',
     NULL, 12, 7, b'1', 'ACTIVE', NOW(6), NOW(6)),

    ('30000000-0000-0000-0000-000000000003', 3, '/1/3/', 3,
     'Dell XPS 13 9340', 'dell-xps-13-9340', 'PRD-XPS13', 'ELECTRONICS',
     'Ultrabook siêu mỏng nhẹ vỏ nhôm nguyên khối, chip Intel Core Ultra 7.',
     '{"cpu":"Intel Core Ultra 7 155H","screen":"13.4 inch FHD+ 120Hz","weight":"1.19 kg"}',
     NULL, 24, 7, b'1', 'ACTIVE', NOW(6), NOW(6)),

    ('30000000-0000-0000-0000-000000000004', 5, '/4/5/', 4,
     'Áo Thun Uniqlo AIRism Cotton', 'ao-thun-uniqlo-airism-cotton', 'PRD-UQ-TS01', 'PHYSICAL',
     'Áo thun dáng rộng thoáng mát công nghệ AIRism, bề mặt cotton mềm mịn.',
     '{"material":"53% Cotton, 47% Polyester","fit":"Oversized"}',
     NULL, 0, 14, b'0', 'ACTIVE', NOW(6), NOW(6)),

    ('30000000-0000-0000-0000-000000000005', 6, '/4/6/', 5,
     'Nike Air Force 1 07', 'nike-air-force-1-07', 'PRD-NK-AF1', 'PHYSICAL',
     'Giày sneaker biểu tượng của Nike với đệm Air êm ái, da tổng hợp cao cấp.',
     '{"upper":"Leather","sole":"Rubber Air"}',
     NULL, 0, 14, b'0', 'ACTIVE', NOW(6), NOW(6)),

    ('30000000-0000-0000-0000-000000000006', 8, '/7/8/', 6,
     'Nồi Chiên Không Dầu Philips Rapid Air', 'noi-chien-khong-dau-philips-rapid-air', 'PRD-PH-AF01', 'ELECTRONICS',
     'Công nghệ Rapid Air giảm đến 90% lượng chất béo, bảng điều khiển cảm ứng.',
     '{"power":"2000W","technology":"Rapid Air","control":"Digital Touch"}',
     NULL, 24, 7, b'1', 'ACTIVE', NOW(6), NOW(6));

-- 6. Seed Product SKUs
INSERT IGNORE INTO product_skus
    (id, product_id, sku_code, variant_attributes_json, variant_label, thumbnail_key, cost_price, original_price, selling_price, weight_grams, stock_quantity, reserved_quantity, sold_quantity, min_stock_alert, status, version, created_at, updated_at)
VALUES
    ('31000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', 'IP16PM-TITAN-256',
     '{"color":"Titan Tự Nhiên","storage":"256GB"}', 'Titan Tự Nhiên - 256GB', NULL,
     28000000.00, 34990000.00, 32990000.00, 227, 25, 0, 4, 5, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000001', 'IP16PM-BLACK-512',
     '{"color":"Titan Đen","storage":"512GB"}', 'Titan Đen - 512GB', NULL,
     33500000.00, 40990000.00, 38990000.00, 227, 15, 0, 2, 5, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000002', 'S24U-BLACK-256',
     '{"color":"Titan Đen","storage":"256GB"}', 'Titan Đen - 256GB', NULL,
     23000000.00, 29990000.00, 26990000.00, 232, 20, 0, 5, 5, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000004', '30000000-0000-0000-0000-000000000003', 'XPS13-16G-512G',
     '{"color":"Trắng","ram":"16GB","storage":"512GB"}', 'Bạc - 16GB / 512GB', NULL,
     32000000.00, 41990000.00, 38990000.00, 1190, 10, 0, 1, 3, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000005', '30000000-0000-0000-0000-000000000004', 'UQ-AIR-WHITE-M',
     '{"color":"Trắng","size":"M"}', 'Trắng - Size M', NULL,
     210000.00, 391000.00, 349000.00, 200, 80, 0, 12, 10, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000006', '30000000-0000-0000-0000-000000000004', 'UQ-AIR-BLACK-L',
     '{"color":"Đen","size":"L"}', 'Đen - Size L', NULL,
     210000.00, 391000.00, 349000.00, 210, 65, 0, 9, 10, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000007', '30000000-0000-0000-0000-000000000005', 'NK-AF1-WHITE-42',
     '{"color":"Trắng","size":"42"}', 'Trắng - Size 42', NULL,
     1900000.00, 2929000.00, 2790000.00, 850, 30, 0, 6, 5, 'ACTIVE', 0, NOW(6), NOW(6)),

    ('31000000-0000-0000-0000-000000000008', '30000000-0000-0000-0000-000000000006', 'PH-AF-BLACK-62L',
     '{"color":"Đen","capacity":"6.2L"}', 'Đen - 6.2L', NULL,
     2100000.00, 3490000.00, 2890000.00, 5600, 18, 0, 3, 5, 'ACTIVE', 0, NOW(6), NOW(6));

-- 7. Seed Initial Inventory Import Transactions
INSERT IGNORE INTO inventory_transactions
    (id, sku_id, type, quantity_change, unit_cost, reference_id, note, created_by, created_at)
VALUES
    ('32000000-0000-0000-0000-000000000001', '31000000-0000-0000-0000-000000000001', 'IMPORT', 29, 28000000.00, 'INIT-SEED', 'Nhập kho khởi tạo hệ thống', '11111111-1111-1111-1111-111111111101', NOW(6)),
    ('32000000-0000-0000-0000-000000000002', '31000000-0000-0000-0000-000000000003', 'IMPORT', 25, 23000000.00, 'INIT-SEED', 'Nhập kho khởi tạo hệ thống', '11111111-1111-1111-1111-111111111101', NOW(6)),
    ('32000000-0000-0000-0000-000000000003', '31000000-0000-0000-0000-000000000005', 'IMPORT', 92,   210000.00, 'INIT-SEED', 'Nhập kho khởi tạo hệ thống', '11111111-1111-1111-1111-111111111101', NOW(6)),
    ('32000000-0000-0000-0000-000000000004', '31000000-0000-0000-0000-000000000008', 'IMPORT', 21,  2100000.00, 'INIT-SEED', 'Nhập kho khởi tạo hệ thống', '11111111-1111-1111-1111-111111111101', NOW(6));
