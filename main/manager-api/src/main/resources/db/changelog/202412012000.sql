-- 创建房间表
CREATE TABLE `room` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `room_name` varchar(50) NOT NULL COMMENT '房间名称',
    `room_number` varchar(20) NOT NULL COMMENT '房间号（唯一标识）',
    `description` varchar(200) DEFAULT NULL COMMENT '房间描述',
    `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '房间状态：0-停用，1-启用',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_user_id` bigint(20) DEFAULT NULL COMMENT '创建人ID',
    `update_user_id` bigint(20) DEFAULT NULL COMMENT '更新人ID',
    `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_number` (`room_number`, `is_deleted`) COMMENT '房间号唯一索引',
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直播房间表'; 