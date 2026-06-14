-- ==============================================
-- Docker环境初始化脚本
-- 创建所有数据库和表结构
-- ==============================================

-- 创建用户数据库
CREATE DATABASE IF NOT EXISTS `cloud_user_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `cloud_user_db`;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱（登录账号）',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT 'user/admin/super_admin',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 收货地址表
CREATE TABLE IF NOT EXISTS `addresses` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(30) NOT NULL COMMENT '收货人',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `province` VARCHAR(20) COMMENT '省',
    `city` VARCHAR(20) COMMENT '市',
    `district` VARCHAR(20) COMMENT '区',
    `detail` VARCHAR(255) COMMENT '详细地址',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '1默认 0否',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- 插入管理员用户 (密码: admin123)
INSERT INTO `users` (`email`, `password_hash`, `nickname`, `role`, `status`) 
SELECT 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '管理员', 'super_admin', 1
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE email = 'admin@example.com');

-- 创建商品数据库
CREATE DATABASE IF NOT EXISTS `cloud_product_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `cloud_product_db`;

-- 商品分类表
CREATE TABLE IF NOT EXISTS `categories` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父分类ID，0为一级',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名',
    `icon` VARCHAR(255) COMMENT '图标',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序值',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS `products` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `description` TEXT COMMENT '详情介绍',
    `main_image` TEXT COMMENT '主图(base64)',
    `images` JSON COMMENT '图片集',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `sales_count` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `is_new` TINYINT NOT NULL DEFAULT 0 COMMENT '是否新品',
    `is_promotion` TINYINT NOT NULL DEFAULT 0 COMMENT '是否促销',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 商品评价表
CREATE TABLE IF NOT EXISTS `evaluations` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_id` BIGINT COMMENT '关联订单',
    `rating` TINYINT NOT NULL COMMENT '1-5星',
    `content` TEXT COMMENT '评价内容',
    `images` JSON COMMENT '评价图片',
    `is_show` TINYINT NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorites` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 插入分类数据
INSERT INTO `categories` (`id`, `name`, `sort_order`) VALUES 
(1, '电子产品', 1),
(2, '服装鞋包', 2),
(3, '家居用品', 3),
(4, '食品饮料', 4)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 创建购物车数据库
CREATE DATABASE IF NOT EXISTS `cloud_cart_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `cloud_cart_db`;

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart_items` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车项ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT COMMENT '选择的规格ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `selected` TINYINT NOT NULL DEFAULT 1 COMMENT '1选中 0未选',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_user_product_sku` (`user_id`, `product_id`, `sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 创建订单数据库
CREATE DATABASE IF NOT EXISTS `cloud_order_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `cloud_order_db`;

-- 订单主表
CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending_pay' COMMENT '订单状态',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '商品总金额',
    `discount_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额',
    `payment_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实际支付金额',
    `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式',
    `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `delivery_company` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
    `delivery_no` VARCHAR(50) DEFAULT NULL COMMENT '快递单号',
    `receiver_name` VARCHAR(30) DEFAULT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货人电话',
    `receiver_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `order_items` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单明细ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` TEXT COMMENT '商品图片',
    `sku_specs` LONGTEXT COMMENT 'SKU规格',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `total_price` DECIMAL(10,2) NOT NULL COMMENT '商品小计',
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 退款记录表
CREATE TABLE IF NOT EXISTS `refunds` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '退款记录ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reason` VARCHAR(255) DEFAULT NULL COMMENT '退款原因',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '退款状态',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `processed_at` DATETIME DEFAULT NULL COMMENT '处理时间',
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';

-- 插入测试订单数据
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `receiver_name`, `receiver_phone`, `receiver_address`) VALUES
('ORD202605240010001', 1, 'pending_pay', 299.00, '张三', '13800138000', '北京市朝阳区')
ON DUPLICATE KEY UPDATE `status` = VALUES(`status`);

-- 返回默认数据库
USE `cloud_user_db`;

-- ==============================================
-- 初始化完成
-- ==============================================