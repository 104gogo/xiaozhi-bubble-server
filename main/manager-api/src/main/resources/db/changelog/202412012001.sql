-- 修改房间表唯一索引，房间号在用户范围内唯一
-- 删除原有的全局唯一索引
DROP INDEX `uk_room_number` ON `room`;

-- 创建新的用户范围内唯一索引
ALTER TABLE `room` ADD UNIQUE KEY `uk_user_room_number` (`create_user_id`, `room_number`, `is_deleted`) COMMENT '用户房间号唯一索引';

-- 添加用户ID索引以提高查询性能
ALTER TABLE `room` ADD KEY `idx_create_user_id` (`create_user_id`) COMMENT '创建用户ID索引'; 