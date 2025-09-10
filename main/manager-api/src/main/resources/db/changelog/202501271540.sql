-- 为live_device表添加当前直播房间字段
ALTER TABLE `live_device` ADD COLUMN `current_room_id` BIGINT COMMENT '当前直播的房间ID';
ALTER TABLE `live_device` ADD COLUMN `current_room_number` VARCHAR(20) COMMENT '当前直播的房间号';

-- 添加索引以提高查询性能
ALTER TABLE `live_device` ADD INDEX `idx_live_device_current_room_id` (`current_room_id`) COMMENT '当前直播房间ID索引';
