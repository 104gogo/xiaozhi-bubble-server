-- 为房间表添加房间类型字段
ALTER TABLE `room` ADD COLUMN `room_type` varchar(20) DEFAULT 'douyin' COMMENT '房间类型：douyin-抖音，kuaishou-快手，shipinghao-视频号，tiktok-TikTok' AFTER `description`;

-- 添加房间类型索引
ALTER TABLE `room` ADD KEY `idx_room_type` (`room_type`) COMMENT '房间类型索引'; 