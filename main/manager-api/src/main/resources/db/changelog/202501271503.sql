-- 为现有的live_device记录根据agent_id关联用户
UPDATE `live_device` ld 
JOIN `ai_agent` ag ON ld.agent_id = ag.id 
SET ld.user_id = ag.user_id 
WHERE ld.user_id IS NULL 
AND ld.agent_id IS NOT NULL 
AND ag.user_id IS NOT NULL; 