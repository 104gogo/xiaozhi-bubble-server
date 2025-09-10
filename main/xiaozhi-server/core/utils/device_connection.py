import logging

# 设置日志
logger = logging.getLogger(__name__)


async def find_device_connection(websocket_server, device_id: str):
    """查找指定设备的连接"""
    try:
        logger.info(f"开始查找设备连接: deviceId={device_id}")
        
        if not websocket_server or not hasattr(websocket_server, 'active_connections'):
            logger.error("WebSocket服务器未初始化或无活跃连接管理")
            return None
        
        logger.info(f"当前活跃连接数: {len(websocket_server.active_connections)}")
        
        # 查找目标设备的连接
        target_connection = None
        for i, connection in enumerate(websocket_server.active_connections):
            logger.debug(f"检查连接 {i}: type={type(connection)}, hasattr device_id={hasattr(connection, 'device_id')}")
            
            if hasattr(connection, 'device_id'):
                logger.debug(f"连接 {i} device_id: {getattr(connection, 'device_id', 'None')}")
                
                if connection.device_id == device_id:
                    logger.info(f"找到目标设备连接: {device_id}")
                    
                    # 检查连接对象的属性
                    logger.debug(f"连接对象类型: {type(connection)}, 属性: {dir(connection)}")
                    
                    # 检查websocket属性
                    if hasattr(connection, 'websocket'):
                        websocket_obj = connection.websocket
                        logger.debug(f"WebSocket对象类型: {type(websocket_obj)}, 属性: {dir(websocket_obj)}")
                        
                        # 安全检查closed属性
                        if websocket_obj:
                            if hasattr(websocket_obj, 'closed'):
                                is_closed = websocket_obj.closed
                                logger.debug(f"WebSocket连接状态: closed={is_closed}")
                                if not is_closed:
                                    target_connection = connection
                                    break
                            else:
                                logger.warning(f"WebSocket对象没有'closed'属性，类型: {type(websocket_obj)}")
                                # 尝试其他方式检查连接状态
                                if hasattr(websocket_obj, 'close_code'):
                                    is_closed = websocket_obj.close_code is not None
                                    logger.debug(f"通过close_code检查连接状态: closed={is_closed}")
                                    if not is_closed:
                                        target_connection = connection
                                        break
                                else:
                                    logger.warning(f"无法确定连接状态，假设连接有效")
                                    target_connection = connection
                                    break
                        else:
                            logger.warning(f"连接的websocket对象为None")
                    else:
                        logger.warning(f"连接对象没有websocket属性")
        
        if not target_connection:
            logger.warning(f"设备 {device_id} 未找到活跃连接")
            return None
            
        return target_connection
        
    except Exception as e:
        logger.error(f"查找设备连接 {device_id} 失败: {type(e).__name__}: {e}")
        import traceback
        logger.error(f"错误堆栈: {traceback.format_exc()}")
        return None
