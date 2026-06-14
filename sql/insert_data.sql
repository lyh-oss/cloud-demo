CREATE TABLE IF NOT EXISTS `banners` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `image` VARCHAR(255) NOT NULL COMMENT '轮播图路径',
    `link` VARCHAR(255) DEFAULT '#' COMMENT '跳转链接',
    `title` VARCHAR(100) DEFAULT '' COMMENT '标题',
    `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
    `status` INT DEFAULT 1 COMMENT '状态：0禁用，1启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

INSERT INTO `banners` (`image`, `link`, `title`, `sort_order`, `status`, `created_at`) VALUES
('/uploads/banner1.jpg', '#', '夏季特惠', 1, 1, '2024-01-01 10:00:00'),
('/uploads/banner2.jpg', '#', '新品上市', 2, 1, '2024-01-01 10:00:00'),
('/uploads/banner3.jpg', '#', '限时折扣', 3, 1, '2024-01-01 10:00:00');

INSERT INTO `users` (`email`, `password_hash`, `nickname`, `avatar`, `role`, `status`, `created_at`, `updated_at`) VALUES
('admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '管理员', 'https://example.com/avatar/admin.jpg', 'admin', 1, '2024-01-01 10:00:00', '2024-01-01 10:00:00'),
('user1@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '用户张三', 'https://example.com/avatar/user1.jpg', 'user', 1, '2024-01-02 11:00:00', '2024-01-02 11:00:00'),
('user2@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '用户李四', 'https://example.com/avatar/user2.jpg', 'user', 1, '2024-01-03 12:00:00', '2024-01-03 12:00:00'),
('user3@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '用户王五', 'https://example.com/avatar/user3.jpg', 'user', 1, '2024-01-04 13:00:00', '2024-01-04 13:00:00'),
('superadmin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '超级管理员', 'https://example.com/avatar/super.jpg', 'super_admin', 1, '2024-01-05 14:00:00', '2024-01-05 14:00:00');

INSERT INTO `categories` (`parent_id`, `name`, `icon`, `sort_order`, `created_at`) VALUES
(0, '电子产品', '📱', 1, '2024-01-01 10:00:00'),
(0, '服装鞋帽', '👕', 2, '2024-01-01 10:00:00'),
(0, '家居用品', '🏠', 3, '2024-01-01 10:00:00'),
(0, '零食', '🍪', 4, '2024-01-01 10:00:00'),
(1, '手机', '📲', 1, '2024-01-02 11:00:00'),
(1, '笔记本电脑', '💻', 2, '2024-01-02 11:00:00'),
(2, '男装', '👔', 1, '2024-01-02 11:00:00'),
(2, '女装', '👗', 2, '2024-01-02 11:00:00'),
(3, '厨房用品', '🍳', 1, '2024-01-02 11:00:00'),
(3, '卧室用品', '🛏️', 2, '2024-01-02 11:00:00'),
(4, '智能手机', '📳', 1, '2024-01-03 12:00:00');

INSERT INTO `products` (`category_id`, `name`, `description`, `main_image`, `images`, `price`, `stock`, `sales_count`, `is_new`, `is_promotion`, `status`, `created_at`, `updated_at`) VALUES
(4, 'iPhone 15 Pro Max', '苹果最新旗舰手机，搭载A17 Pro芯片，钛金属设计', 'https://example.com/images/iphone15.jpg', '["https://example.com/images/iphone15-1.jpg","https://example.com/images/iphone15-2.jpg","https://example.com/images/iphone15-3.jpg"]', 9999.00, 100, 500, 1, 1, 1, '2024-01-01 10:00:00', '2024-01-01 10:00:00'),
(5, 'MacBook Pro 16寸', 'M3 Max芯片，36GB统一内存，1TB SSD', 'https://example.com/images/macbook.jpg', '["https://example.com/images/macbook-1.jpg","https://example.com/images/macbook-2.jpg"]', 19999.00, 50, 200, 1, 0, 1, '2024-01-02 11:00:00', '2024-01-02 11:00:00'),
(6, '休闲运动T恤', '纯棉面料，透气舒适，适合日常穿着', 'https://example.com/images/tshirt.jpg', '["https://example.com/images/tshirt-1.jpg","https://example.com/images/tshirt-2.jpg"]', 99.00, 500, 2000, 0, 1, 1, '2024-01-03 12:00:00', '2024-01-03 12:00:00'),
(7, '女士连衣裙', '夏季新款，优雅气质，多种颜色可选', 'https://example.com/images/dress.jpg', '["https://example.com/images/dress-1.jpg","https://example.com/images/dress-2.jpg","https://example.com/images/dress-3.jpg"]', 199.00, 200, 800, 1, 1, 1, '2024-01-04 13:00:00', '2024-01-04 13:00:00'),
(8, '不粘锅套装', '麦饭石涂层，不粘易清洗，三件套', 'https://example.com/images/pan.jpg', '["https://example.com/images/pan-1.jpg","https://example.com/images/pan-2.jpg"]', 299.00, 150, 300, 0, 0, 1, '2024-01-05 14:00:00', '2024-01-05 14:00:00');

INSERT INTO `evaluations` (`product_id`, `user_id`, `order_id`, `rating`, `content`, `images`, `is_show`, `created_at`) VALUES
(1, 2, 1001, 5, '手机非常好用，性能强劲，拍照效果一流！', '["https://example.com/review/1-1.jpg"]', 1, '2024-01-10 10:00:00'),
(1, 3, 1002, 4, '整体不错，就是价格有点贵', NULL, 1, '2024-01-11 11:00:00'),
(2, 2, 1003, 5, 'MacBook Pro性能超强，工作效率提升很多', '["https://example.com/review/2-1.jpg","https://example.com/review/2-2.jpg"]', 1, '2024-01-12 12:00:00'),
(3, 4, 1004, 5, 'T恤质量很好，穿着舒服，性价比高', NULL, 1, '2024-01-13 13:00:00'),
(4, 2, 1005, 4, '裙子很漂亮，就是尺码偏小了一点', '["https://example.com/review/4-1.jpg"]', 1, '2024-01-14 14:00:00');

INSERT INTO `favorites` (`user_id`, `product_id`, `created_at`) VALUES
(2, 1, '2024-01-06 10:00:00'),
(2, 2, '2024-01-07 11:00:00'),
(3, 1, '2024-01-08 12:00:00'),
(3, 3, '2024-01-09 13:00:00'),
(4, 4, '2024-01-10 14:00:00');

INSERT INTO `cart_items` (`user_id`, `product_id`, `sku_id`, `quantity`, `selected`, `created_at`, `updated_at`) VALUES
(2, 1, NULL, 1, 1, '2024-01-15 10:00:00', '2024-01-15 10:00:00'),
(2, 3, NULL, 2, 1, '2024-01-16 11:00:00', '2024-01-16 11:00:00'),
(3, 2, NULL, 1, 0, '2024-01-17 12:00:00', '2024-01-17 12:00:00'),
(3, 4, NULL, 1, 1, '2024-01-18 13:00:00', '2024-01-18 13:00:00'),
(4, 5, NULL, 3, 1, '2024-01-19 14:00:00', '2024-01-19 14:00:00');