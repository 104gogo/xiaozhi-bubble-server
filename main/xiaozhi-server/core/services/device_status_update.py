import requests
import json
from datetime import datetime
from typing import Dict, Any, Optional
from config.logger import setup_logging

TAG = __name__
logger = setup_logging()


class DeviceStatusUpdateService:
    """设备状态更新服务 - 将设备状态变更同步到manager-api"""
    
    def __init__(self, config: Dict[str, Any]):
        self.config = config
        self.manager_api_config = config.get("manager-api", {})
        self.enabled = self._check_sync_enabled()
        
    def _check_sync_enabled(self) -> bool:
        """检查是否启用同步功能"""
        if not self.manager_api_config:
            return False
            
        url = self.manager_api_config.get("url")
        secret = self.manager_api_config.get("secret")
        
        if not url or not secret or "你" in secret:
            logger.bind(tag=TAG).warning("manager-api配置不完整，设备状态更新功能已禁用")
            return False
            
        return True
    
    def update_device_status(self, device_id: str, control_type: str, value: Any, success: bool) -> bool:
        """更新设备状态到manager-api"""
        if not self.enabled:
            return True
            
        try:
            # 构建状态更新数据
            update_data = {
                "deviceId": device_id,
                "controlType": control_type,
                "value": value,
                "success": success,
                "timestamp": datetime.now().strftime('%Y-%m-%d %H:%M:%S')
            }
            
            return self._send_update_request("/device/live/update-status", update_data)
            
        except Exception as e:
            logger.bind(tag=TAG).error(f"更新设备状态失败: deviceId={device_id}, controlType={control_type}, error={e}")
            return False
    
    def _send_update_request(self, endpoint: str, data: Dict[str, Any]) -> bool:
        """发送状态更新请求到manager-api"""
        try:
            url = self.manager_api_config.get("url") + endpoint
            headers = {
                "Content-Type": "application/json",
                "Authorization": f"Bearer {self.manager_api_config.get('secret')}"
            }
            
            response = requests.post(url, json=data, headers=headers, timeout=10.0)
            
            if response.status_code == 200:
                result = response.json()
                if result.get("code") == 0:
                    logger.bind(tag=TAG).info(f"设备状态更新成功: deviceId={data.get('deviceId')}, controlType={data.get('controlType')}")
                    return True
                else:
                    logger.bind(tag=TAG).error(f"状态更新请求失败: {result.get('msg', '未知错误')}")
                    return False
            else:
                logger.bind(tag=TAG).error(f"状态更新请求HTTP错误: {response.status_code}")
                return False
                
        except Exception as e:
            logger.bind(tag=TAG).error(f"发送状态更新请求异常: {e}")
            return False

