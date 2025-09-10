-- 为live_device表添加用户关联字段
ALTER TABLE `live_device` ADD COLUMN `user_id` BIGINT COMMENT '关联用户ID';

-- 添加用户ID索引
ALTER TABLE `live_device` ADD INDEX `idx_live_device_user_id` (`user_id`) COMMENT '用户ID索引';

-- 添加外键约束（可选，如果需要强制引用完整性）
-- ALTER TABLE `live_device` ADD CONSTRAINT `fk_live_device_user_id` 
-- FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL; 