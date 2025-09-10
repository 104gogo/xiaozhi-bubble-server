import json
import asyncio
from collections import deque, defaultdict
from aiohttp import web
from config.logger import setup_logging
from core.utils.device_connection import find_device_connection

TAG = __name__


class DeviceControlHandler:
    """设备消息处理器，用于接收来自manager-api的消息转发请求"""
    
    def __init__(self, config: dict, websocket_server=None):
        self.config = config
        self.websocket_server = websocket_server
        self.logger = setup_logging()
    
    async def handle_device_status(self, request):
        """处理获取设备直播状态列表请求"""
        try:
            self.logger.bind(tag=TAG).info("收到获取设备状态列表请求")
            
            # 如果有WebSocket服务器，获取当前在线设备列表
            online_devices = set()
            if self.websocket_server and hasattr(self.websocket_server, 'active_connections'):
                for connection in self.websocket_server.active_connections:
                    if hasattr(connection, 'device_id') and connection.device_id:
                        online_devices.add(connection.device_id)
            
            # 构建返回数据 - 直接使用在线设备列表
            result = []
            for device_id in online_devices:
                result.append({
                    "device_id": device_id,
                    "is_online": True
                })
            
            self.logger.bind(tag=TAG).info(f"返回 {len(result)} 个设备的状态")
            return web.json_response({
                'status': 'success',
                'data': result
            })
            
        except Exception as e:
            self.logger.bind(tag=TAG).error(f"获取设备状态列表时发生异常: {e}", exc_info=True)
            return web.json_response({
                'status': 'error',
                'message': f'获取状态列表时发生异常: {str(e)}'
            }, status=500)

    async def handle_options(self, request):
        """处理OPTIONS请求（CORS预检）"""
        return web.Response(
            headers={
                'Access-Control-Allow-Origin': '*',
                'Access-Control-Allow-Methods': 'GET, OPTIONS',
                'Access-Control-Allow-Headers': 'Content-Type, Authorization',
                'Access-Control-Max-Age': '86400'
            }
        )
