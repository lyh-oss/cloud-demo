-- 订单模块建表语句
-- 数据库: cloud_demo

-- ----------------------------
-- 1. 订单主表 orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending_pay' COMMENT '订单状态: pending_pay-待支付, pending_deliver-待发货, pending_receive-待收货, completed-已完成, cancelled-已取消, refunding-退款中',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '商品总金额',
  `discount_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额',
  `payment_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实际支付金额',
  `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式: alipay-支付宝, wechat-微信支付, simulate-模拟支付',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `delivery_company` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
  `delivery_no` VARCHAR(50) DEFAULT NULL COMMENT '快递单号',
  `receiver_name` VARCHAR(30) DEFAULT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货人电话',
  `receiver_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
  `created_at` DATETIME DEFAULT NULL COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- ----------------------------
-- 2. 订单明细表 order_items
-- ----------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
  `sku_specs` JSON DEFAULT NULL COMMENT 'SKU规格(JSON格式)',
  `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '商品小计',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ----------------------------
-- 3. 退款记录表 refunds
-- ----------------------------
DROP TABLE IF EXISTS `refunds`;
CREATE TABLE `refunds` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '退款记录ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '退款原因',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '退款状态: pending-待处理, approved-已同意, rejected-已拒绝',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
  `created_at` DATETIME DEFAULT NULL COMMENT '申请时间',
  `processed_at` DATETIME DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';

-- ----------------------------
-- 插入5条假数据
-- ----------------------------

-- 订单1: 待支付状态
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `discount_amount`, `payment_amount`, `payment_method`, `receiver_name`, `receiver_phone`, `receiver_address`, `remark`, `created_at`, `updated_at`) VALUES
('ORD202605240010001', 1, 'pending_pay', 299.00, 0.00, 299.00, 'simulate', '张三', '13800138000', '北京市朝阳区建国路88号', '请尽快发货', '2026-05-24 10:30:00', '2026-05-24 10:30:00');

-- 订单2: 待发货状态
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `discount_amount`, `payment_amount`, `payment_method`, `payment_time`, `receiver_name`, `receiver_phone`, `receiver_address`, `remark`, `created_at`, `updated_at`) VALUES
('ORD202605240020002', 1, 'pending_deliver', 599.00, 50.00, 549.00, 'alipay', '2026-05-24 11:15:00', '张三', '13800138000', '北京市朝阳区建国路88号', '生日礼物,小心轻放', '2026-05-24 11:00:00', '2026-05-24 11:15:00');

-- 订单3: 待收货状态
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `discount_amount`, `payment_amount`, `payment_method`, `payment_time`, `delivery_company`, `delivery_no`, `receiver_name`, `receiver_phone`, `receiver_address`, `created_at`, `updated_at`) VALUES
('ORD202605230030003', 2, 'pending_receive', 1299.00, 100.00, 1199.00, 'wechat', '2026-05-23 15:30:00', '顺丰速运', 'SF1234567890', '李四', '13900139000', '上海市浦东新区世纪大道1000号', '2026-05-23 14:00:00', '2026-05-23 18:00:00');

-- 订单4: 已完成状态
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `discount_amount`, `payment_amount`, `payment_method`, `payment_time`, `delivery_company`, `delivery_no`, `receiver_name`, `receiver_phone`, `receiver_address`, `created_at`, `updated_at`) VALUES
('ORD202605200040004', 2, 'completed', 89.00, 0.00, 89.00, 'simulate', '2026-05-20 09:00:00', '中通快递', 'ZT0987654321', '李四', '13900139000', '上海市浦东新区世纪大道1000号', '2026-05-20 08:30:00', '2026-05-22 14:00:00');

-- 订单5: 退款中状态
INSERT INTO `orders` (`order_no`, `user_id`, `status`, `total_amount`, `discount_amount`, `payment_amount`, `payment_method`, `payment_time`, `receiver_name`, `receiver_phone`, `receiver_address`, `created_at`, `updated_at`) VALUES
('ORD202605240050005', 3, 'refunding', 399.00, 0.00, 399.00, 'alipay', '2026-05-24 08:00:00', '王五', '13700137000', '广州市天河区天河路123号', '商品与描述不符', '2026-05-24 07:30:00', '2026-05-24 09:00:00');

-- ----------------------------
-- 插入订单明细数据
-- ----------------------------

-- 订单1的明细 (订单号: ORD202605240010001)
INSERT INTO `order_items` (`order_id`, `product_id`, `sku_id`, `product_name`, `product_image`, `price`, `quantity`, `total_price`) VALUES
(1, 1, NULL, 'iPhone 15 Pro Max 256G 钛金色', 'https://img.cdn.cloud-demo.com/iphone15.jpg', 299.00, 1, 299.00);

-- 订单2的明细 (订单号: ORD202605240020002)
INSERT INTO `order_items` (`order_id`, `product_id`, `sku_id`, `product_name`, `product_image`, `price`, `quantity`, `total_price`) VALUES
(2, 2, NULL, '戴森吹风机 HD15', 'https://img.cdn.cloud-demo.com/dyson.jpg', 299.00, 1, 299.00),
(2, 3, NULL, '小米手环8 Pro', 'https://img.cdn.cloud-demo.com/miband.jpg', 299.00, 1, 299.00);

-- 订单3的明细 (订单号: ORD202605230030003)
INSERT INTO `order_items` (`order_id`, `product_id`, `sku_id`, `product_name`, `product_image`, `price`, `quantity`, `total_price`) VALUES
(3, 4, NULL, '索尼WH-1000XM5降噪耳机', 'https://img.cdn.cloud-demo.com/sony-xm5.jpg', 2599.00, 1, 2599.00),
(3, 5, NULL, 'AirPods Pro 2', 'https://img.cdn.cloud-demo.com/airpods.jpg', 1899.00, 1, 1899.00);

-- 订单4的明细 (订单号: ORD202605200040004)
INSERT INTO `order_items` (`order_id`, `product_id`, `sku_id`, `product_name`, `product_image`, `price`, `quantity`, `total_price`) VALUES
(4, 6, NULL, '小米充电宝 20000mAh', 'https://img.cdn.cloud-demo.com/powerbank.jpg', 89.00, 1, 89.00);

-- 订单5的明细 (订单号: ORD202605240050005)
INSERT INTO `order_items` (`order_id`, `product_id`, `sku_id`, `product_name`, `product_image`, `price`, `quantity`, `total_price`) VALUES
(5, 7, NULL, '华为Mate60 Pro 512G', 'https://img.cdn.cloud-demo.com/mate60.jpg', 6999.00, 1, 6999.00);

-- ----------------------------
-- 插入退款记录数据
-- ----------------------------

-- 订单5的退款申请
INSERT INTO `refunds` (`order_id`, `user_id`, `reason`, `status`, `amount`, `created_at`) VALUES
(5, 3, '商品与描述不符，收到后发现颜色不对', 'pending', 399.00, '2026-05-24 09:00:00');
