-- 本文件用于添加系统截止日期参数，无需手动执行，在项目启动时会自动执行
-- --------------------------------------------------------

-- 添加系统截止日期参数
INSERT INTO `sys_params` (id, param_code, param_value, value_type, param_type, remark) VALUES (600, 'system.expire_date', '2025-08-20', 'string', 1, '系统截止日期，格式：yyyy-MM-dd'); 