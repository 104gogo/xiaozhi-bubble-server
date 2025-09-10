#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
设备消息保存接口测试文件
用于测试 /api/device/save-message 接口

运行方式:
python test_device_save_message.py
"""

import asyncio
import aiohttp
import json
import time
from typing import Dict, Any
from urllib.parse import urlencode


class DeviceSaveMessageTester:
    """设备消息保存测试器"""
    
    def __init__(self, base_url: str = "http://localhost:8203"):
        self.base_url = base_url
        self.api_url = f"{base_url}/api/device/save-message"
    
    async def save_test_message(self, test_data: Dict[str, Any]) -> Dict[str, Any]:
        """保存测试消息"""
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
        """测试单条消息保存"""
        test_data = {
            "deviceId": '30:ed:a0:14:4e:cc',
            "content": '你好',
            "messageType": 'text',
            "sender": "单条测试",
            "timestamp": int(time.time() * 1000),
        }
        
        print(f"保存单条测试消息到设备队列: {test_data['deviceId']}")
        print(f"消息内容: {test_data['content']}")
        print(f"消息类型: {test_data['messageType']}")
        
        result = await self.save_test_message(test_data)
        
        print(f"HTTP状态码: {result['status_code']}")
        if 'response' in result:
            print(f"响应内容: {json.dumps(result['response'], ensure_ascii=False, indent=2)}")
            response_data = result['response']
            if response_data.get('status') == 'success' and 'queueLength' in response_data:
                print(f"当前队列长度: {response_data['queueLength']}")
        elif 'error' in result:
            print(f"请求错误: {result['error']}")
    
    async def test_multiple_messages(self):
        """测试多条消息保存"""
        test_messages = [
            {"content": "今天天气如何", "messageType": "text"},
            {"content": "我们去吃汉堡吧", "messageType": "text"},
            {"content": "一起去幼儿园吧", "messageType": "text"},
            {"content": "帮我推荐一本书", "messageType": "text"},
        ]
        
        device_id = '30:ed:a0:14:4e:cc'
        # device_id = '94:a9:90:29:0d:24'
        
        print(f"\n开始测试多条消息保存到设备: {device_id}")
        print(f"将保存 {len(test_messages)} 条消息")
        
        for i, msg_data in enumerate(test_messages, 1):
            test_data = {
                "deviceId": device_id,
                "content": msg_data["content"],
                "messageType": msg_data["messageType"],
                "sender": f"多条测试-{i}",
                "timestamp": int(time.time() * 1000),
            }
            
            print(f"\n保存第 {i} 条消息:")
            print(f"  内容: {test_data['content']}")
            print(f"  类型: {test_data['messageType']}")
            
            result = await self.save_test_message(test_data)
            
            print(f"  HTTP状态码: {result['status_code']}")
            if 'response' in result:
                response_data = result['response']
                print(f"  状态: {response_data.get('status', 'unknown')}")
                if 'queueLength' in response_data:
                    print(f"  队列长度: {response_data['queueLength']}")
            elif 'error' in result:
                print(f"  请求错误: {result['error']}")
            
            # 稍微延迟一下，避免请求过快
            await asyncio.sleep(0.1)


def main():
    """主函数"""
    # 可以修改服务器地址和端口
    server_url = "http://localhost:8203"
    
    tester = DeviceSaveMessageTester(server_url)
    
    print("设备消息保存接口测试工具")
    print("=" * 50)
    
    async def run_tests():
        # 测试单条消息保存
        print("1. 测试单条消息保存:")
        await tester.test_single_message()
        
        # 测试多条消息保存
        print("\n" + "=" * 50)
        print("2. 测试多条消息保存:")
        await tester.test_multiple_messages()
        
        print("\n" + "=" * 50)
        print("测试完成！")
        print("注意：保存的消息需要设备发送 new_message 请求才会被发送到设备")
    
    asyncio.run(run_tests())


if __name__ == "__main__":
    main()
