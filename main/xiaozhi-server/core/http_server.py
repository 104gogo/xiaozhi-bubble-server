import asyncio
from aiohttp import web
from aiohttp_cors import setup as cors_setup, ResourceOptions
from config.logger import setup_logging
from core.api.device_message_handler import DeviceMessageHandler
from core.api.device_control_handler import DeviceControlHandler
from core.services.device_sync import DeviceSyncService
from core.services.device_status_update import DeviceStatusUpdateService

TAG = __name__


class SimpleHttpServer:
    def __init__(self, config: dict, websocket_server=None):
        self.config = config
        self.websocket_server = websocket_server  # WebSocket服务器引用，可以后续设置
        self.logger = setup_logging()

        # 初始化设备消息处理器
        self.device_message_handler = DeviceMessageHandler(config, websocket_server)  
        # 初始化设备控制处理器
        self.device_control_handler = DeviceControlHandler(config, websocket_server)

        # 初始化设备同步服务
        self.device_sync_service = DeviceSyncService(config)
        
        # 初始化设备状态更新服务
        self.device_status_update_service = DeviceStatusUpdateService(config)
        
    
    def update_websocket_server(self, websocket_server):
        """更新WebSocket服务器引用"""
        self.websocket_server = websocket_server
        self.device_message_handler.websocket_server = websocket_server
        
        # 让WebSocket服务器能够访问设备状态更新服务
        websocket_server.device_status_update_service = self.device_status_update_service
        
    def _get_websocket_url(self, local_ip: str, port: int) -> str:
        """获取websocket地址

        Args:
            local_ip: 本地IP地址
            port: 端口号

        Returns:
            str: websocket地址
        """
        server_config = self.config["server"]
        websocket_config = server_config.get("websocket")

        if websocket_config and "你" not in websocket_config:
            return websocket_config
        else:
            return f"ws://{local_ip}:{port}/xiaozhi/v1/"

    async def start(self):
        try:
            server_config = self.config["server"]
            host = server_config.get("ip", "0.0.0.0")
            port = int(server_config.get("http_port", 8203))

            self.logger.bind(tag=TAG).info(f"正在启动HTTP服务器，地址: {host}:{port}")

            if port:
                app = web.Application()
               
                # 添加设备消息路由
                device_message_routes = [
                    web.post("/api/device/send-message", self.device_message_handler.handle_send_message),
                    web.options("/api/device/send-message", self.device_message_handler.handle_options),
                    web.post("/api/device/save-message", self.device_message_handler.handle_save_message),
                    web.options("/api/device/save-message", self.device_message_handler.handle_options),
                ]
                app.add_routes(device_message_routes)

                 # 添加设备控制路由
                device_control_routes = [
                    web.get("/api/device/status", self.device_control_handler.handle_device_status),
                    web.options("/api/device/status", self.device_control_handler.handle_options),
                ]
                app.add_routes(device_control_routes)
                
                # 运行服务
                runner = web.AppRunner(app)
                await runner.setup()
                site = web.TCPSite(runner, host, port)
                await site.start()
                
                # 输出HTTP服务器启动成功日志
                self.logger.bind(tag=TAG).info(f"HTTP服务器启动成功!")
                self.logger.bind(tag=TAG).info(f"设备消息API: http://{host}:{port}/api/device/send-message")
                self.logger.bind(tag=TAG).info(f"设备状态API: http://{host}:{port}/api/device/status")

                # 保持服务运行
                while True:
                    await asyncio.sleep(3600)  # 每隔 1 小时检查一次
            else:
                self.logger.bind(tag=TAG).warning("HTTP端口未配置，跳过HTTP服务器启动")
                
        except Exception as e:
            self.logger.bind(tag=TAG).error(f"HTTP服务器启动失败: {e}")
            raise
