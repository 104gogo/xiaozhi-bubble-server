-- 修正live_device表结构，使其符合系统规范
DROP TABLE IF EXISTS `live_device`;
CREATE TABLE `live_device` (
    `id` VARCHAR(32) NOT NULL COMMENT '设备唯一标识',
    `device_id` VARCHAR(32) NOT NULL COMMENT '设备ID（来自连接头信息）',
    `mac_address` VARCHAR(50) COMMENT 'MAC地址',
    `client_ip` VARCHAR(45) COMMENT '客户端IP地址',
    `session_id` VARCHAR(64) COMMENT '当前会话ID',
    `is_online` TINYINT UNSIGNED DEFAULT 0 COMMENT '是否在线(0 离线/1 在线)',
    `last_connected_at` DATETIME COMMENT '最后连接时间',
    `last_disconnected_at` DATETIME COMMENT '最后断开时间',
    `board` VARCHAR(50) COMMENT '设备硬件型号',
    `alias` VARCHAR(64) DEFAULT NULL COMMENT '设备别名',
    `agent_id` VARCHAR(32) COMMENT '智能体ID',
    `app_version` VARCHAR(20) COMMENT '固件版本号',
    `audio_format` VARCHAR(20) DEFAULT 'opus' COMMENT '音频格式',
    `user_agent` VARCHAR(255) COMMENT '用户代理信息',
    `websocket_url` VARCHAR(255) COMMENT 'WebSocket连接地址',
    `connection_count` INT UNSIGNED DEFAULT 1 COMMENT '连接次数统计',
    `total_duration` BIGINT UNSIGNED DEFAULT 0 COMMENT '总连接时长(秒)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '首次创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_id` (`device_id`) COMMENT '设备ID唯一索引',
    INDEX `idx_live_device_mac` (`mac_address`) COMMENT 'MAC地址索引',
    INDEX `idx_live_device_online` (`is_online`) COMMENT '在线状态索引',
    INDEX `idx_live_device_last_connected` (`last_connected_at`) COMMENT '最后连接时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实时设备连接信息表'; 