-- 更新sys_params表中参数的默认值

-- 修改无语音输入断开连接时间为1200秒（20分钟）
UPDATE `sys_params` SET `param_value` = '1200' WHERE `param_code` = 'close_connection_no_voice_time';

-- 修改系统名称为xiaozhi-bubble-server
UPDATE `sys_params` SET `param_value` = 'xiaozhi-bubble-server' WHERE `param_code` = 'server.name';

-- 修改允许用户注册设置为true
UPDATE `sys_params` SET `param_value` = 'true' WHERE `param_code` = 'server.allow_user_register';
