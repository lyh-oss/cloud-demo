-- ========================================
-- 修复 users 表结构
-- ========================================

-- 1. 查看当前表结构
DESCRIBE users;

-- 2. 删除 password_hash 列（如果存在）
ALTER TABLE users DROP COLUMN IF EXISTS password_hash;

-- 3. 再次查看表结构
DESCRIBE users;

-- 4. 查看现有数据
SELECT * FROM users;
