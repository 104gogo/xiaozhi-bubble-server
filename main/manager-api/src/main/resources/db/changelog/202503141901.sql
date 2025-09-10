-- 更新live_device表结构：添加新的设备状态字段，删除多余字段 (修复版本)

-- 添加新的设备状态字段
SET @sql = '';
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'audio_speaker_volume';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN audio_speaker_volume INT COMMENT ''音响音量''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'screen_brightness';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN screen_brightness INT COMMENT ''屏幕亮度''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'screen_theme';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN screen_theme VARCHAR(20) COMMENT ''屏幕主题''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'battery_level';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN battery_level INT COMMENT ''电池电量''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'battery_charging';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN battery_charging TINYINT UNSIGNED COMMENT ''电池充电状态(0 未充电/1 充电中)''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'network_type';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN network_type VARCHAR(20) COMMENT ''网络类型''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'network_ssid';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN network_ssid VARCHAR(100) COMMENT ''网络SSID''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'network_carrier';
SET @sql = IF(@col_exists = 0, 'ALTER TABLE live_device ADD COLUMN network_carrier VARCHAR(50) COMMENT ''网络运营商''', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除多余字段
SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'agent_id';
SET @sql = IF(@col_exists > 0, 'ALTER TABLE live_device DROP COLUMN agent_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'user_agent';
SET @sql = IF(@col_exists > 0, 'ALTER TABLE live_device DROP COLUMN user_agent', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'current_room_id';
SET @sql = IF(@col_exists > 0, 'ALTER TABLE live_device DROP COLUMN current_room_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'live_device' AND column_name = 'current_room_number';
SET @sql = IF(@col_exists > 0, 'ALTER TABLE live_device DROP COLUMN current_room_number', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除相关索引
SELECT COUNT(*) INTO @idx_exists FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'live_device' AND index_name = 'idx_live_device_current_room_id';
SET @sql = IF(@idx_exists > 0, 'ALTER TABLE live_device DROP INDEX idx_live_device_current_room_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
