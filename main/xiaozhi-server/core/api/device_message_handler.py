import json
import asyncio
from collections import deque, defaultdict
from aiohttp import web
from config.logger import setup_logging
from core.utils.device_connection import find_device_connection

TAG = __name__


class DeviceMessageHandler:
    """设备消息处理器，用于接收来自manager-api的消息转发请求"""
    
    def __init__(self, config: dict, websocket_server=None):
        self.config = config
        self.websocket_server = websocket_server
        self.logger = setup_logging()
        # 消息存储，按设备ID分别存储，每个设备最多存储10条消息
        self.device_message_queues = defaultdict(lambda: deque(maxlen=10))
    
    async def handle_send_message(self, request):
        """处理发送消息到设备的请求"""
        try:
            # 优先从POST请求的JSON body中获取数据，如果没有则从查询参数获取
            data = {}
            if request.content_type == 'application/json':
                try:
                    data = await request.json()
                except Exception as e:
                    self.logger.bind(tag=TAG).warning(f"无法解析JSON数据: {e}")
                    data = {}
            
            # 如果没有JSON数据，则从查询参数获取
            if not data:
                data = dict(request.query)
            
            device_id = data.get("deviceId")
            content = data.get("content")
            message_type = data.get("messageType", "text")
            sender = data.get("sender", "管理员")
            timestamp = data.get("timestamp", None)
            if timestamp:
                try:
                    timestamp = int(timestamp)
                except ValueError:
                    timestamp = None
            
            self.logger.bind(tag=TAG).info(f"收到设备消息发送请求: deviceId={device_id}, messageType={message_type}")
            
            if not device_id or not content:
                return web.json_response({
                    "status": "error",
                    "message": "设备ID和消息内容不能为空"
                }, status=400)
            
            # 处理控制消息类型
            processed_content = content
            if message_type == "control":
                try:
                    # 如果content已经是JSON字符串，直接使用
                    if isinstance(content, str):
                        try:
                            # 尝试解析JSON，如果成功说明已经是JSON格式
                            json.loads(content)
                            processed_content = content
                            self.logger.bind(tag=TAG).info(f"content已是JSON格式，直接使用: {processed_content}")
                        except json.JSONDecodeError:
                            # 如果解析失败，说明是普通字符串，需要构建控制消息格式
                            control_message = {
                                "type": content,
                                "data": {}
                            }
                            processed_content = json.dumps(control_message, ensure_ascii=False)
                            self.logger.bind(tag=TAG).info(f"构建控制消息: {processed_content}")
                    else:
                        # 如果不是字符串，按原逻辑处理
                        control_message = {
                            "type": content,
                            "data": {}
                        }
                        processed_content = json.dumps(control_message, ensure_ascii=False)
                        self.logger.bind(tag=TAG).info(f"处理非字符串控制消息: {processed_content}")
                    
                except Exception as e:
                    self.logger.bind(tag=TAG).error(f"解析控制消息失败: {e}, 原始内容: {content}")
                    return web.json_response({
                        "status": "error",
                        "message": f"控制消息格式错误: {str(e)}"
                    }, status=400)
            
            # 查找对应的设备连接
            success = await self._send_message_to_device(device_id, processed_content, message_type, sender, timestamp)
            
            if success:
                return web.json_response({
                    "status": "success",
                    "message": "消息发送成功"
                })
            else:
                return web.json_response({
                    "status": "error", 
                    "message": "设备不在线或发送失败"
                }, status=404)
                
        except Exception as e:
            self.logger.bind(tag=TAG).error(f"处理设备消息发送请求失败: {e}")
            return web.json_response({
                "status": "error",
                "message": f"处理请求失败: {str(e)}"
            }, status=500)
    
    async def _send_message_to_device(self, device_id: str, content: str, message_type: str, sender: str, timestamp: int) -> bool:
        """发送消息到指定设备"""
        try:
            self.logger.bind(tag=TAG).info(f"开始发送消息到设备: deviceId={device_id}, messageType={message_type}, sender={sender}")
            
            # 查找目标设备的连接
            target_connection = await find_device_connection(self.websocket_server, device_id)
            if not target_connection:
                self.logger.bind(tag=TAG).warning(f"设备 {device_id} 未找到活跃连接")
                return False
            
            self.logger.bind(tag=TAG).info(f"准备发送消息到设备 {device_id}")
            
            # 构建消息
            message = {
                "type": "admin_message",
                "content": content,
                "messageType": message_type,
                "sender": sender,
                "timestamp": timestamp or int(asyncio.get_event_loop().time() * 1000),
                "deviceId": device_id,
            }
            
            self.logger.bind(tag=TAG).info(f"构建的消息: {json.dumps(message, ensure_ascii=False)}")
            
            # 发送消息到设备
            try:
                await target_connection.websocket.send(json.dumps(message, ensure_ascii=False))
                self.logger.bind(tag=TAG).info(f"成功发送消息到设备 {device_id}: {content[:50]}...")
                return True
            except Exception as send_error:
                self.logger.bind(tag=TAG).error(f"发送消息时出错: {type(send_error).__name__}: {send_error}")
                return False
            
        except Exception as e:
            self.logger.bind(tag=TAG).error(f"发送消息到设备 {device_id} 失败: {type(e).__name__}: {e}")
            import traceback
            self.logger.bind(tag=TAG).error(f"错误堆栈: {traceback.format_exc()}")
            return False
    
    async def handle_save_message(self, request):
        """处理保存消息的请求，消息会存储在队列中等待设备请求时发送"""
        try:
            # 获取查询参数
            query = request.query
            device_id = query.get("deviceId")
            content = query.get("content") 
            message_type = query.get("messageType", "text")
            sender = query.get("sender", "管理员")
            timestamp = query.get("timestamp", None)
            if timestamp:
                try:
                    timestamp = int(timestamp)
                except ValueError:
                    timestamp = None
            # self.logger.bind(tag=TAG).info(f"收到设备消息保存请求: deviceId={device_id}, messageType={message_type}")
            
            if not device_id or not content:
                return web.json_response({
                    "status": "error",
                    "message": "设备ID和消息内容不能为空"
                }, status=400)
            
            # 处理控制消息类型
            processed_content = content
            if message_type == "control":
                try:
                    # 如果content已经是JSON字符串，直接使用
                    if isinstance(content, str):
                        try:
                            # 尝试解析JSON，如果成功说明已经是JSON格式
                            json.loads(content)
                            processed_content = content
                            self.logger.bind(tag=TAG).info(f"content已是JSON格式，直接使用: {processed_content}")
                        except json.JSONDecodeError:
                            # 如果解析失败，说明是普通字符串，需要构建控制消息格式
                            control_message = {
                                "type": content,
                                "data": {}
                            }
                            processed_content = json.dumps(control_message, ensure_ascii=False)
                            self.logger.bind(tag=TAG).info(f"构建控制消息: {processed_content}")
                    else:
                        # 如果不是字符串，按原逻辑处理
                        control_message = {
                            "type": content,
                            "data": {}
                        }
                        processed_content = json.dumps(control_message, ensure_ascii=False)
                        self.logger.bind(tag=TAG).info(f"处理非字符串控制消息: {processed_content}")
                    
                except Exception as e:
                    self.logger.bind(tag=TAG).error(f"解析控制消息失败: {e}, 原始内容: {content}")
                    return web.json_response({
                        "status": "error",
                        "message": f"控制消息格式错误: {str(e)}"
                    }, status=400)
            
            # 构建消息对象
            message = {
                "type": "admin_message",
                "content": processed_content,
                "messageType": message_type,
                "sender": sender,
                "timestamp": timestamp or int(asyncio.get_event_loop().time() * 1000),
                "deviceId": device_id,
            }
            
            # 将消息添加到对应设备的队列中
            self.device_message_queues[device_id].append(message)
            
            self.logger.bind(tag=TAG).info(f"消息 {message['content'][:50]}... 已保存到设备 {device_id} 的队列中, 当前队列长度: {len(self.device_message_queues[device_id])}")
            
            return web.json_response({
                "status": "success",
                "message": "消息保存成功",
                "queueLength": len(self.device_message_queues[device_id])
            })
                
        except Exception as e:
            self.logger.bind(tag=TAG).error(f"处理设备消息保存请求失败: {e}")
            return web.json_response({
                "status": "error",
                "message": f"处理请求失败: {str(e)}"
            }, status=500)
    
    def get_next_message(self, device_id: str):
        """获取指定设备的下一条消息"""
        if device_id in self.device_message_queues and self.device_message_queues[device_id]:
            return self.device_message_queues[device_id].popleft()
        return None
    
    def get_queue_length(self, device_id: str) -> int:
        """获取指定设备的消息队列长度"""
        return len(self.device_message_queues.get(device_id, []))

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
