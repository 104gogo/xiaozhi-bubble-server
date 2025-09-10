import requests
import json
from datetime import datetime
from typing import Dict, Any, Optional
from config.logger import setup_logging

TAG = __name__
logger = setup_logging()


class DeviceSyncService:
    """设备信息同步服务 - 将xiaozhi-server的设备数据同步到manager-api"""
    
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
            logger.bind(tag=TAG).warning("manager-api配置不完整，设备信息同步功能已禁用")
            return False
            
        return True
    
    def sync_device_connected(self, device_info: Dict[str, Any]) -> bool:
        """同步设备连接信息到manager-api"""
        if not self.enabled:
            return True
            
        try:
            # 构建同步数据
            sync_data = {
                "deviceId": device_info.get("device_id"),
                "macAddress": device_info.get("mac_address"),
                "clientIp": device_info.get("client_ip"),
                "sessionId": device_info.get("session_id"),
                "isOnline": 1,
                "lastConnectedAt": datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
                "board": device_info.get("board"),
                "alias": device_info.get("alias"),
                "appVersion": device_info.get("app_version"),
                "audioFormat": device_info.get("audio_format", "opus"),
                "websocketUrl": device_info.get("websocket_url"),
                "audioSpeakerVolume": device_info.get("audio_speaker_volume"),
                "screenBrightness": device_info.get("screen_brightness"),
                "screenTheme": device_info.get("screen_theme"),
                "batteryLevel": device_info.get("battery_level"),
                "batteryCharging": self._convert_bool_to_int(device_info.get("battery_charging")),
                "networkType": device_info.get("network_type"),
                "networkSsid": device_info.get("network_ssid"),
                "networkCarrier": device_info.get("network_carrier")
            }
            
            return self._send_sync_request("/device/live/sync/connected", sync_data)
            
        except Exception as e:
            logger.bind(tag=TAG).error(f"同步设备连接信息失败: {e}")
            return False
    
    def sync_device_disconnected(self, device_id: str, session_id: str = None) -> bool:
        """同步设备断开信息到manager-api"""
        if not self.enabled:
            return True
            
        try:
            sync_data = {
                "deviceId": device_id,
                "sessionId": session_id,
                "isOnline": 0,
                "lastDisconnectedAt": datetime.now().strftime('%Y-%m-%d %H:%M:%S')
            }
            
            return self._send_sync_request("/device/live/sync/disconnected", sync_data)
            
        except Exception as e:
            logger.bind(tag=TAG).error(f"同步设备断开信息失败: {e}")
            return False
    
    def _send_sync_request(self, endpoint: str, data: Dict[str, Any]) -> bool:
        """发送同步请求到manager-api"""
        try:
            url = self.manager_api_config.get("url") + endpoint
            headers = {
                "Content-Type": "application/json",
                "Authorization": f"Bearer {self.manager_api_config.get('secret')}"
            }
            
            response = requests.post(url, json=data, headers=headers, timeout=10.0)
            
            if response.status_code == 200:
                result = response.json()
                print(result)
                if result.get("code") == 0:
                    return True
                else:
                    logger.bind(tag=TAG).error(f"同步请求失败: {result.get('msg', '未知错误')}")
                    return False
            else:
                logger.bind(tag=TAG).error(f"同步请求HTTP错误: {response.status_code}")
                return False
                
        except Exception as e:
            logger.bind(tag=TAG).error(f"发送同步请求异常: {e}")
            return False 

    def _convert_bool_to_int(self, value) -> Optional[int]:
        """将布尔值转换为整数，用于Java后端兼容性"""
        if value is None:
            return None
        if isinstance(value, bool):
            return 1 if value else 0
        if isinstance(value, int):
            return value
        # 尝试转换字符串
        if isinstance(value, str):
            if value.lower() in ('true', '1'):
                return 1
            elif value.lower() in ('false', '0'):
                return 0
        return None