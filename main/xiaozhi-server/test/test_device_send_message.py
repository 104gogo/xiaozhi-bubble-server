#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
设备消息发送接口测试文件
用于测试 /api/device/send-message 接口

运行方式:
python test_device_send_message.py
"""

import asyncio
import aiohttp
import json
import time
from typing import Dict, Any
from urllib.parse import urlencode


class DeviceSendMessageTester:
    """设备消息发送测试器"""
    
    def __init__(self, base_url: str = "http://localhost:8203"):
        self.base_url = base_url
        self.api_url = f"{base_url}/api/device/send-message"
    
    async def send_test_message(self, test_data: Dict[str, Any]) -> Dict[str, Any]:
        """发送测试消息"""
        try:
            # 将数据转换为查询参数
            query_params = urlencode(test_data)
            url_with_params = f"{self.api_url}?{query_params}"
            
            async with aiohttp.ClientSession() as session:
                async with session.get(url_with_params) as response:
                    result = {
                        'status_code': response.status,
                        'response': await response.json()
                    }
                    return result
        except Exception as e:
            return {
                'status_code': -1,
                'error': str(e)
            }
    
    async def test_single_message(self):
        """测试单条消息发送"""
        test_data = {
            "deviceId": '30:ed:a0:14:4e:cc',
            "content": '你好',
            "messageType": 'text',
            "sender": "单条测试",
            "timestamp": int(time.time() * 1000),
        }
        
        print(f"发送单条测试消息到设备: {test_data['deviceId']}")
        print(f"消息内容: {test_data['content']}")
        print(f"消息类型: {test_data['messageType']}")
        
        result = await self.send_test_message(test_data)
        
        print(f"HTTP状态码: {result['status_code']}")
        if 'response' in result:
            print(f"响应内容: {json.dumps(result['response'], ensure_ascii=False, indent=2)}")
        elif 'error' in result:
            print(f"请求错误: {result['error']}")


def main():
    """主函数"""
    # 可以修改服务器地址和端口
    server_url = "http://localhost:8203"
    
    tester = DeviceSendMessageTester(server_url)
    
    print("设备消息发送接口测试工具")
    
    asyncio.run(tester.test_single_message())


if __name__ == "__main__":
    main()
