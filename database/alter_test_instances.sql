-- ==================================================
-- 测试实例表结构升级脚本
-- 添加时间：2026-04-21
-- 目的：添加一次性链接相关字段
-- ==================================================

USE knowledge_test_platform;

-- 添加实例代码字段
ALTER TABLE test_instances
ADD COLUMN instance_code VARCHAR(32) DEFAULT NULL COMMENT '实例代码（用于一次性链接）';

-- 添加使用时间字段
ALTER TABLE test_instances
ADD COLUMN used_at DATETIME DEFAULT NULL COMMENT '使用时间';

-- 添加唯一索引
ALTER TABLE test_instances
ADD UNIQUE KEY uk_instance_code (instance_code);

-- 更新状态枚举，添加ACTIVE和USED状态
-- 注意：MySQL不支持直接修改ENUM，需要重建表或使用SET
ALTER TABLE test_instances
MODIFY COLUMN status ENUM('ACTIVE', 'USED', 'IN_PROGRESS', 'COMPLETED', 'EXPIRED') DEFAULT 'ACTIVE' COMMENT '状态';

-- 更新现有数据的默认状态
UPDATE test_instances SET status = 'ACTIVE' WHERE status = 'IN_PROGRESS' AND user_id IS NULL;

-- 创建索引优化查询性能
CREATE INDEX idx_instance_code ON test_instances(instance_code);
CREATE INDEX idx_instance_status ON test_instances(instance_code, status);

SELECT '测试实例表结构升级完成' as message;