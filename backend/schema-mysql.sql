-- ============================================================
-- ECOMMERCE SHOPCO - MySQL Database Schema
-- Generated from Prisma Schema
-- Database: ecommerce_shopco
-- ============================================================

-- Drop tables if exists (reverse order of dependencies)
DROP TABLE IF EXISTS `banner`;
DROP TABLE IF EXISTS `static_page`;
DROP TABLE IF EXISTS `audit_log`;
DROP TABLE IF EXISTS `wishlist_item`;
DROP TABLE IF EXISTS `coupon_excluded_category`;
DROP TABLE IF EXISTS `coupon_excluded_product`;
DROP TABLE IF EXISTS `coupon_applicable_category`;
DROP TABLE IF EXISTS `coupon_applicable_product`;
DROP TABLE IF EXISTS `coupon`;
DROP TABLE IF EXISTS `review`;
DROP TABLE IF EXISTS `order_status_history`;
DROP TABLE IF EXISTS `payment`;
DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS `cart_item`;
DROP TABLE IF EXISTS `cart`;
DROP TABLE IF EXISTS `product_tag`;
DROP TABLE IF EXISTS `tag`;
DROP TABLE IF EXISTS `product_image`;
DROP TABLE IF EXISTS `product_variant`;
DROP TABLE IF EXISTS `product`;
DROP TABLE IF EXISTS `brand`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `address`;
DROP TABLE IF EXISTS `verification`;
DROP TABLE IF EXISTS `account`;
DROP TABLE IF EXISTS `session`;
DROP TABLE IF EXISTS `user`;

-- ============================================================
-- 1. USER AUTHENTICATION TABLES
-- ============================================================

CREATE TABLE `user` (
    `id` VARCHAR(255) PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL,
    `email` VARCHAR(255) NOT NULL UNIQUE,
    `email_verified` BOOLEAN DEFAULT FALSE,
    `image` VARCHAR(500),
    `role` VARCHAR(50),
    `banned` BOOLEAN DEFAULT FALSE,
    `ban_reason` TEXT,
    `ban_expires` DATETIME,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `session` (
    `id` VARCHAR(255) PRIMARY KEY,
    `expires_at` DATETIME NOT NULL,
    `token` VARCHAR(500) NOT NULL UNIQUE,
    `ip_address` VARCHAR(100),
    `user_agent` VARCHAR(500),
    `user_id` VARCHAR(255) NOT NULL,
    `impersonated_by` VARCHAR(255),
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_token (`token`),
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `account` (
    `id` VARCHAR(255) PRIMARY KEY,
    `account_id` VARCHAR(255) NOT NULL,
    `provider_id` VARCHAR(255) NOT NULL,
    `user_id` VARCHAR(255) NOT NULL,
    `access_token` TEXT,
    `refresh_token` TEXT,
    `id_token` TEXT,
    `access_token_expires_at` DATETIME,
    `refresh_token_expires_at` DATETIME,
    `scope` VARCHAR(500),
    `password` VARCHAR(500),
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `verification` (
    `id` VARCHAR(255) PRIMARY KEY,
    `identifier` VARCHAR(255) NOT NULL,
    `value` VARCHAR(500) NOT NULL,
    `expires_at` DATETIME NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. ADDRESS TABLE
-- ============================================================

CREATE TABLE `address` (
    `id` VARCHAR(255) PRIMARY KEY,
    `user_id` VARCHAR(255) NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(50) NOT NULL,
    `address_line` VARCHAR(500) NOT NULL,
    `city` VARCHAR(100) NOT NULL,
    `district` VARCHAR(100) NOT NULL,
    `province` VARCHAR(100) NOT NULL,
    `postal_code` VARCHAR(20),
    `is_default` BOOLEAN DEFAULT FALSE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. PRODUCT CATALOG TABLES
-- ============================================================

CREATE TABLE `category` (
    `id` VARCHAR(255) PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL UNIQUE,
    `description` TEXT,
    `image_url` VARCHAR(500),
    `parent_id` VARCHAR(255),
    `sort_order` INT DEFAULT 0,
    `active` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`parent_id`) REFERENCES `category`(`id`) ON DELETE SET NULL,
    INDEX idx_slug (`slug`),
    INDEX idx_parent_id (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `brand` (
    `id` VARCHAR(255) PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL UNIQUE,
    `description` TEXT,
    `logo_url` VARCHAR(500),
    `active` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_slug (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `product` (
    `id` VARCHAR(255) PRIMARY KEY,
    `name` VARCHAR(500) NOT NULL,
    `slug` VARCHAR(500) NOT NULL UNIQUE,
    `description` TEXT,
    `brand_id` VARCHAR(255),
    `category_id` VARCHAR(255),
    `default_image` VARCHAR(500),
    `seo_meta_title` VARCHAR(500),
    `seo_meta_desc` TEXT,
    `status` ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`brand_id`) REFERENCES `brand`(`id`) ON DELETE SET NULL,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL,
    INDEX idx_slug (`slug`),
    INDEX idx_status (`status`),
    INDEX idx_brand_id (`brand_id`),
    INDEX idx_category_id (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `product_variant` (
    `id` VARCHAR(255) PRIMARY KEY,
    `product_id` VARCHAR(255) NOT NULL,
    `sku` VARCHAR(255) UNIQUE,
    `attributes` JSON,
    `price` DECIMAL(12, 2) NOT NULL,
    `sale_price` DECIMAL(12, 2),
    `stock_quantity` INT DEFAULT 0,
    `weight` FLOAT,
    `barcode` VARCHAR(255),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE,
    INDEX idx_product_id (`product_id`),
    INDEX idx_sku (`sku`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `product_image` (
    `id` VARCHAR(255) PRIMARY KEY,
    `product_id` VARCHAR(255) NOT NULL,
    `variant_id` VARCHAR(255),
    `url` VARCHAR(500) NOT NULL,
    `alt_text` VARCHAR(500),
    `sort_order` INT DEFAULT 0,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`variant_id`) REFERENCES `product_variant`(`id`) ON DELETE SET NULL,
    INDEX idx_product_id (`product_id`),
    INDEX idx_variant_id (`variant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `tag` (
    `id` VARCHAR(255) PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL UNIQUE,
    `slug` VARCHAR(255) NOT NULL UNIQUE,
    INDEX idx_slug (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `product_tag` (
    `product_id` VARCHAR(255) NOT NULL,
    `tag_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`product_id`, `tag_id`),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`tag_id`) REFERENCES `tag`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. CART TABLES
-- ============================================================

CREATE TABLE `cart` (
    `id` VARCHAR(255) PRIMARY KEY,
    `user_id` VARCHAR(255) UNIQUE,
    `session_id` VARCHAR(255) UNIQUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`),
    INDEX idx_session_id (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `cart_item` (
    `id` VARCHAR(255) PRIMARY KEY,
    `cart_id` VARCHAR(255) NOT NULL,
    `variant_id` VARCHAR(255) NOT NULL,
    `quantity` INT NOT NULL,
    `price_at_add` DECIMAL(12, 2) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`cart_id`) REFERENCES `cart`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`variant_id`) REFERENCES `product_variant`(`id`) ON DELETE CASCADE,
    INDEX idx_cart_id (`cart_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. ORDER & PAYMENT TABLES
-- ============================================================

CREATE TABLE `order` (
    `id` VARCHAR(255) PRIMARY KEY,
    `order_no` VARCHAR(255) NOT NULL UNIQUE,
    `user_id` VARCHAR(255) NOT NULL,
    `total_amount` DECIMAL(12, 2) NOT NULL,
    `shipping_fee` DECIMAL(12, 2) DEFAULT 0,
    `discount_amount` DECIMAL(12, 2) DEFAULT 0,
    `final_amount` DECIMAL(12, 2) NOT NULL,
    `pay_status` ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED', 'PARTIALLY_REFUNDED') DEFAULT 'PENDING',
    `order_status` ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED', 'REFUNDED') DEFAULT 'PENDING',
    `payment_method` VARCHAR(100),
    `shipping_address` JSON NOT NULL,
    `notes` TEXT,
    `admin_notes` TEXT,
    `tracking_number` VARCHAR(255),
    `coupon_id` VARCHAR(255),
    `applied_coupon_code` VARCHAR(255),
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT,
    INDEX idx_order_no (`order_no`),
    INDEX idx_user_id (`user_id`),
    INDEX idx_order_status (`order_status`),
    INDEX idx_pay_status (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `order_item` (
    `id` VARCHAR(255) PRIMARY KEY,
    `order_id` VARCHAR(255) NOT NULL,
    `variant_id` VARCHAR(255) NOT NULL,
    `product_name` VARCHAR(500) NOT NULL,
    `variant_attributes` JSON,
    `unit_price` DECIMAL(12, 2) NOT NULL,
    `quantity` INT NOT NULL,
    `subtotal` DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (`order_id`) REFERENCES `order`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`variant_id`) REFERENCES `product_variant`(`id`) ON DELETE RESTRICT,
    INDEX idx_order_id (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `payment` (
    `id` VARCHAR(255) PRIMARY KEY,
    `order_id` VARCHAR(255) NOT NULL,
    `provider` VARCHAR(100) NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `amount` DECIMAL(12, 2) NOT NULL,
    `provider_txn_id` VARCHAR(255),
    `metadata` JSON,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `order`(`id`) ON DELETE CASCADE,
    INDEX idx_order_id (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `order_status_history` (
    `id` VARCHAR(255) PRIMARY KEY,
    `order_id` VARCHAR(255) NOT NULL,
    `status` ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED', 'REFUNDED') NOT NULL,
    `notes` TEXT,
    `changed_by` VARCHAR(255),
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `order`(`id`) ON DELETE CASCADE,
    INDEX idx_order_id (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. REVIEW TABLE
-- ============================================================

CREATE TABLE `review` (
    `id` VARCHAR(255) PRIMARY KEY,
    `product_id` VARCHAR(255) NOT NULL,
    `user_id` VARCHAR(255) NOT NULL,
    `order_item_id` VARCHAR(255) UNIQUE,
    `rating` INT NOT NULL,
    `title` VARCHAR(500),
    `body` TEXT,
    `status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`order_item_id`) REFERENCES `order_item`(`id`) ON DELETE SET NULL,
    INDEX idx_product_id (`product_id`),
    INDEX idx_user_id (`user_id`),
    INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. COUPON TABLES
-- ============================================================

CREATE TABLE `coupon` (
    `id` VARCHAR(255) PRIMARY KEY,
    `code` VARCHAR(255) NOT NULL UNIQUE,
    `type` ENUM('PERCENT', 'FIXED', 'FREE_SHIPPING') NOT NULL,
    `value` DECIMAL(12, 2) NOT NULL,
    `description` TEXT,
    `min_order_amount` DECIMAL(12, 2),
    `starts_at` DATETIME NOT NULL,
    `ends_at` DATETIME NOT NULL,
    `usage_limit` INT,
    `used_count` INT DEFAULT 0,
    `usage_limit_per_user` INT DEFAULT 1,
    `active` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_code (`code`),
    INDEX idx_active (`active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add foreign key to order table
ALTER TABLE `order` ADD FOREIGN KEY (`coupon_id`) REFERENCES `coupon`(`id`) ON DELETE SET NULL;

CREATE TABLE `coupon_applicable_product` (
    `coupon_id` VARCHAR(255) NOT NULL,
    `product_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`coupon_id`, `product_id`),
    FOREIGN KEY (`coupon_id`) REFERENCES `coupon`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `coupon_applicable_category` (
    `coupon_id` VARCHAR(255) NOT NULL,
    `category_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`coupon_id`, `category_id`),
    FOREIGN KEY (`coupon_id`) REFERENCES `coupon`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `coupon_excluded_product` (
    `coupon_id` VARCHAR(255) NOT NULL,
    `product_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`coupon_id`, `product_id`),
    FOREIGN KEY (`coupon_id`) REFERENCES `coupon`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `coupon_excluded_category` (
    `coupon_id` VARCHAR(255) NOT NULL,
    `category_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`coupon_id`, `category_id`),
    FOREIGN KEY (`coupon_id`) REFERENCES `coupon`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 8. WISHLIST TABLE
-- ============================================================

CREATE TABLE `wishlist_item` (
    `id` VARCHAR(255) PRIMARY KEY,
    `user_id` VARCHAR(255) NOT NULL,
    `product_id` VARCHAR(255) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `unique_user_product` (`user_id`, `product_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 9. AUDIT LOG TABLE
-- ============================================================

CREATE TABLE `audit_log` (
    `id` VARCHAR(255) PRIMARY KEY,
    `user_id` VARCHAR(255),
    `action` VARCHAR(255) NOT NULL,
    `entity` VARCHAR(255) NOT NULL,
    `entity_id` VARCHAR(255),
    `message` TEXT NOT NULL,
    `metadata` JSON,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL,
    INDEX idx_entity (`entity`, `entity_id`),
    INDEX idx_created_at (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 10. CMS TABLES
-- ============================================================

CREATE TABLE `static_page` (
    `id` VARCHAR(255) PRIMARY KEY,
    `title` VARCHAR(500) NOT NULL,
    `slug` VARCHAR(500) NOT NULL UNIQUE,
    `content` TEXT NOT NULL,
    `active` BOOLEAN DEFAULT TRUE,
    `seo_title` VARCHAR(500),
    `seo_desc` TEXT,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_slug (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `banner` (
    `id` VARCHAR(255) PRIMARY KEY,
    `title` VARCHAR(500) NOT NULL,
    `image_url` VARCHAR(500) NOT NULL,
    `link_url` VARCHAR(500),
    `position` VARCHAR(100) NOT NULL,
    `sort_order` INT DEFAULT 0,
    `active` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_position (`position`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- END OF SCHEMA
-- ============================================================
