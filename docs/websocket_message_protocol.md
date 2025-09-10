# XiaoZhi WebSocket 通信协议文档

本文档描述了XiaoZhi系统中WebSocket通信的消息格式和协议规范。

## 概述

XiaoZhi系统使用WebSocket进行实时双向通信，支持设备与服务器之间的音频、文本、控制等多种类型的消息交换。

## 消息格式规范

所有WebSocket消息均采用JSON格式，基本结构如下：

```json
{
  "type": "message_type",
  "content": "message_content",
  // 其他字段根据消息类型而定
}
```

## 消息类型

### 1. 设备 → 服务器消息

#### 1.1 Hello消息 (`hello`)
设备连接时发送的初始化消息。

**格式：**
```json
{
  "type": "hello",
  "audio_params": {
    "format": "opus"  // 音频格式
  },
  "features": {
    "mcp": true  // 是否支持MCP
  }
}
```

**用途：** 建立连接，协商音频格式和功能特性。

#### 1.2 Listen消息 (`listen`)
语音监听状态控制消息。

**格式：**
```json
{
  "type": "listen",
  "mode": "voice_mode",  // 可选：客户端拾音模式
  "state": "start|stop|detect",  // 监听状态
  "text": "detected_text"  // 可选：检测到的文本（仅在state为detect时）
}
```

**状态说明：**
- `start`: 开始语音输入
- `stop`: 停止语音输入
- `detect`: 检测到语音内容

#### 1.3 Abort消息 (`abort`)
中止当前操作的消息。

**格式：**
```json
{
  "type": "abort"
}
```

#### 1.4 IoT消息 (`iot`)
设备状态和IoT描述符消息。

**格式：**
```json
{
  "type": "iot",
  "descriptors": {
    // IoT设备描述符
  },
  "states": {
    // IoT设备状态
  }
}
```

#### 1.5 MCP消息 (`mcp`)
MCP (Model Context Protocol) 消息。

**格式：**
```json
{
  "type": "mcp",
  "payload": {
    // MCP负载数据
  }
}
```

#### 1.6 服务器消息 (`server`)
设备向服务器发送的管理消息。

**格式：**
```json
{
  "type": "server",
  "action": "update_config|restart",
  "content": {
    "secret": "api_secret"
  }
}
```

**动作类型：**
- `update_config`: 更新配置
- `restart`: 重启服务器

#### 1.7 新消息请求 (`new_message`)
设备请求获取待发送消息。

**格式：**
```json
{
  "type": "new_message"
}
```

### 2. 服务器 → 设备消息

#### 2.1 管理员消息 (`admin_message`)
从管理后台发送到设备的消息。

**格式：**
```json
{
  "type": "admin_message",
  "content": "message_content",
  "messageType": "text|control",
  "sender": "管理员",
  "timestamp": 1642678800000,
  "deviceId": "device_id",
}
```

**消息类型：**
- `text`: 文本消息
- `control`: 控制消息

#### 2.2 控制消息格式
当`messageType`为`control`时，`content`字段包含控制指令：

**音量控制：**
```json
{
  "type": "admin_message",
  "content": "{\"type\":\"audio_speaker_volume\",\"data\":50}",
  "messageType": "control"
}
```

**亮度控制：**
```json
{
  "type": "admin_message", 
  "content": "{\"type\":\"screen_brightness\",\"data\":80}",
  "messageType": "control"
}
```

#### 2.3 服务器响应消息
服务器对设备请求的响应。

**配置更新响应：**
```json
{
  "type": "server",
  "status": "success|error",
  "message": "操作结果描述",
  "content": {
    "action": "update_config"
  }
}
```

### 3. HTTP API消息转发

#### 3.1 发送消息到设备
**端点：** `POST /api/device/send-message`

**请求格式：**
```json
{
  "deviceId": "设备ID",
  "content": "消息内容",
  "messageType": "text|control",
  "sender": "发送者",
  "timestamp": 1642678800000,
  "roomId": "房间ID"
}
```

**响应格式：**
```json
{
  "status": "success|error",
  "message": "操作结果描述"
}
```

#### 3.2 保存消息到队列
**端点：** `GET /api/device/save-message`

**查询参数：**
- `deviceId`: 设备ID
- `content`: 消息内容
- `messageType`: 消息类型 (text|control)
- `sender`: 发送者
- `timestamp`: 时间戳
- `roomId`: 房间ID

## 消息处理流程

### 1. 设备连接流程
1. 设备发送`hello`消息建立连接
2. 服务器响应welcome消息，包含音频参数配置
3. 如果支持MCP，初始化MCP客户端并获取工具列表

### 2. 语音交互流程
1. 设备发送`listen`消息，状态为`start`
2. 语音检测完成后，发送`listen`消息，状态为`detect`，包含识别文本
3. 服务器处理文本并返回响应
4. 设备发送`listen`消息，状态为`stop`结束交互

### 3. 控制消息流程
1. 管理后台通过HTTP API发送控制消息
2. 服务器将消息转发给目标设备
3. 设备接收并执行控制指令
4. 服务器同步更新数据库中的设备状态

### 4. 消息队列机制
1. 当设备离线时，消息保存在服务器队列中
2. 设备上线后发送`new_message`请求
3. 服务器返回队列中的待发送消息
4. 每个设备队列最多保存10条消息

## 错误处理

### 1. 连接错误
- 设备ID验证失败
- 音频格式不支持
- 权限验证失败

### 2. 消息格式错误
- JSON解析失败
- 必填字段缺失
- 数据类型不匹配

### 3. 控制命令错误
- 设备不在线
- 控制参数超出范围
- 设备不支持该控制类型

## 安全机制

### 1. 设备认证
- 基于设备ID的连接验证
- API secret验证机制

### 2. 权限控制
- 用户只能控制自己的设备
- 超级管理员拥有所有权限

### 3. 敏感信息过滤
- 日志中自动过滤secret等敏感信息
- 连接状态安全检查

## 配置参数

### 1. 音频参数
```json
{
  "format": "opus",  // 支持的音频格式
  "sample_rate": 16000,
  "channels": 1
}
```

### 2. 功能特性
```json
{
  "mcp": true,  // MCP支持
  "tts": true,  // TTS支持
  "asr": true   // ASR支持
}
```

### 3. 队列配置
- 每设备最大队列长度：10条消息
- 消息存储时间：设备重连后清空
- 并发连接限制：根据服务器配置

## 示例代码

### JavaScript客户端示例
```javascript
const ws = new WebSocket('ws://localhost:8203');

// 发送hello消息
ws.send(JSON.stringify({
  type: 'hello',
  audio_params: { format: 'opus' },
  features: { mcp: true }
}));

// 监听消息
ws.onmessage = function(event) {
  const message = JSON.parse(event.data);
  console.log('收到消息:', message);
};
```

### Python服务端示例
```python
import json
import asyncio
import websockets

async def handle_message(websocket, path):
    async for message in websocket:
        data = json.loads(message)
        if data['type'] == 'hello':
            # 处理hello消息
            await websocket.send(json.dumps({
                'type': 'welcome',
                'audio_params': {'format': 'opus'}
            }))
```

## 版本历史

- v1.0: 基础消息协议
- v1.1: 添加MCP支持
- v1.2: 增强控制消息格式
- v1.3: 完善错误处理机制

## 联系信息

如有问题或建议，请联系开发团队。
