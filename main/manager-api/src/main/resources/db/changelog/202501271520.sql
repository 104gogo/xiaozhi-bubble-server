-- 为房间表添加互动配置字段
ALTER TABLE `room` 
ADD COLUMN `interactive_config` JSON NULL COMMENT '互动配置（JSON格式，包含暖场、欢迎、点赞、关注、礼物等配置）' 
AFTER `description`; 