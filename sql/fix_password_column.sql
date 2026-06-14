-- 检查当前表结构
DESCRIBE users;

-- 如果存在 password 列，修改为 password_hash
ALTER TABLE users CHANGE COLUMN password password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希';

-- 验证修改后的表结构
DESCRIBE users;
