-- ============================================================================
-- 01 - Initialize all schemas for BEJ Microservices + Keycloak
-- Auto-executed on first MySQL container startup (/docker-entrypoint-initdb.d)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS keycloak_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bej_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bej_product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bej_order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bej_staff_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
