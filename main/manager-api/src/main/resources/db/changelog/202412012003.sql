-- 创建房间类型表
CREATE TABLE `sys_room_type` (
    `id` bigint NOT NULL COMMENT 'id',
    `type_code` varchar(20) NOT NULL COMMENT '房间类型编码',
    `type_name` varchar(50) NOT NULL COMMENT '房间类型名称',
    `type_color` varchar(20) DEFAULT 'default' COMMENT '标签颜色：primary、success、warning、danger、info、default',
    `remark` varchar(255) COMMENT '备注',
    `sort` int unsigned DEFAULT 0 COMMENT '排序',
    `status` tinyint DEFAULT 1 COMMENT '状态：0-停用，1-启用',
    `creator` bigint COMMENT '创建者',
    `create_date` datetime COMMENT '创建时间',
    `updater` bigint COMMENT '更新者',
    `update_date` datetime COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_code` (`type_code`),
    KEY `idx_sort` (`sort`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间类型表';

-- 插入初始房间类型数据
INSERT INTO `sys_room_type` (`id`, `type_code`, `type_name`, `type_color`, `remark`, `sort`, `status`, `creator`, `create_date`, `updater`, `update_date`) VALUES 
(1, 'douyin', '抖音', 'primary', '抖音直播平台', 1, 1, 1, NOW(), 1, NOW()),
(2, 'kuaishou', '快手', 'warning', '快手直播平台', 2, 1, 1, NOW(), 1, NOW()),
(3, 'shipinghao', '视频号', 'success', '微信视频号直播平台', 3, 1, 1, NOW(), 1, NOW()),
(4, 'tiktok', 'TikTok', 'info', 'TikTok国际版直播平台', 4, 1, 1, NOW(), 1, NOW()); 