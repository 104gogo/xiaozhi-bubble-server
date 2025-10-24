# xiaozhi-bubble-server（小智泡泡系统）

## 项目介绍

[【开源】你的第二个小智服务端-小智泡泡系统](https://www.bilibili.com/video/BV17YsGz1EWB)

xiaozhi-bubble-server（小智泡泡系统）是一个元项目，在[xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server)项目基础上进行了修改和扩展。感谢xiaozhi-esp32-server项目大佬们的奉献。

### 项目特点

- **元项目/基座项目**：本项目是一个可扩展的基础框架，你可以在此基础上添加自己的功能模块
- **AI驱动开发**：通过AI技术和本项目的基础架构，能够快速开发出属于你自己的应用
- **模块化设计**：项目采用模块化设计，便于功能扩展和维护
- **配套硬件支持**：需要配合我fork的[xiaozhi-esp32](https://github.com/104gogo/xiaozhi-esp32)项目中的`feat/bubble-server-open`分支一起使用

### 技术交流
作者：[空白泡泡糖果](https://space.bilibili.com/3546810853362135)
小智泡泡系统交流群：1067997159

## 功能特性

### 已实现的基础功能

- **设备连接管理**：支持与小智设备进行稳定连接和通信
- **设备状态监控**：在系统中实时查看小智设备的在线状态和基础信息
- **多设备管理**：支持同时管理多个小智设备，统一配置和监控
- **远程设备控制**：
  - 在线调节设备音量
  - 在线调节设备屏幕亮度

### 计划开发功能

- **MQTT支持**：集成MQTT协议，增强设备间通信能力
- **视频功能**：支持视频流传输和处理
- **录音功能**：提供音频录制和存储功能
- **对讲功能**：实现设备间双向语音通信

# 使用指南

## 运行
### 1.安装MySQL数据库

如果本机已经安装了MySQL，可以直接在数据库中创建名为`xiaozhi_bubble_server`的数据库。

```sql
CREATE DATABASE xiaozhi_bubble_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

如果还没有MySQL，你可以通过docker安装mysql

```
docker run --name xiaozhi-bubble-server-db -e MYSQL_ROOT_PASSWORD=123456 -p 3307:3306 -e MYSQL_DATABASE=xiaozhi_bubble_server -e MYSQL_INITDB_ARGS="--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci" -e TZ=Asia/Shanghai -d mysql:latest
```

### 2.安装redis

如果还没有Redis，你可以通过docker安装redis

```
docker run --name xiaozhi-bubble-server-redis -d -p 6380:6379 redis
```

## 3.运行manager-api程序

3.1 安装JDK21，设置JDK环境变量

3.2 安装Maven，设置Maven环境变量

3.3 使用Vscode编程工具，安装好Java环境相关插件

3.4 使用Vscode编程工具加载manager-api模块

在`src/main/resources/application-dev.yml`中配置数据库连接信息

```
spring:
  datasource:
    username: root
    password: 123456
```
在`src/main/resources/application-dev.yml`中配置Redis连接信息
```
spring:
    data:
      redis:
        host: localhost
        port: 6380
        password:
        database: 0
```

3.5 运行主程序

本项目为SpringBoot项目，启动方式为：

```
cd main/manager-api
mvn spring-boot:run
```

当你看到输出日志时，说明你的`manager-api`启动成功了。

```
2025-xx-xx 22:11:12.445 [main] INFO  c.a.d.s.b.a.DruidDataSourceAutoConfigure - Init DruidDataSource
2025-xx-xx 21:28:53.873 [main] INFO  xiaozhi.AdminApplication - Started AdminApplication in 16.057 seconds (process running for 17.941)
http://localhost:8202/xiaozhi/doc.html
```

### 4.运行manager-web程序

4.1 安装nodejs

4.2 使用Vscode编程工具加载manager-web模块

终端命令进入manager-web目录下

```
npm install
```
然后启动
```
npm run serve
```

请注意，如果你的manager-api的接口不在`http://localhost:8202`，请在开发时，修改
`main/manager-web/.env.development`中的路径

运行成功后，你需要使用浏览器，打开`小智泡泡系统`，链接：http://127.0.0.1:8201 ，注册第一个用户。第一个用户即是超级管理员，以后的用户都是普通用户。普通用户只能绑定设备和配置智能体;超级管理员可以进行用户管理、参数配置等功能。

### 5.安装Python环境

本项目使用`conda`管理依赖环境。如果不方便安装`conda`，需要根据实际的操作系统安装好`libopus`和`ffmpeg`。
如果确定使用`conda`，则安装好后，开始执行以下命令。

重要提示！windows 用户，可以通过安装`Anaconda`来管理环境。安装好`Anaconda`后，在`开始`那里搜索`anaconda`相关的关键词，
找到`Anaconda Prpmpt`，使用管理员身份运行它。

```
conda remove -n xiaozhi-bubble-server --all -y
conda create -n xiaozhi-bubble-server python=3.10 -y
conda activate xiaozhi-bubble-server

# 添加清华源通道
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/pkgs/main
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/pkgs/free
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/cloud/conda-forge

conda install libopus -y
conda install ffmpeg -y
```

请注意，以上命令，不是一股脑执行就成功的，你需要一步步执行，每一步执行完后，都检查一下输出的日志，查看是否成功。

### 6.安装本项目依赖

你先要下载本项目源码，地址：

```
# 继续使用conda环境
conda activate xiaozhi-bubble-server
# 进入到你的项目根目录，再进入main/xiaozhi-server
cd main/xiaozhi-server
pip config set global.index-url https://mirrors.aliyun.com/pypi/simple/
pip install -r requirements.txt
```

### 7.配置项目文件

使用超级管理员账号，登录小智泡泡系统，在顶部菜单找到`参数管理`，找到列表中第一条数据，参数编码是`server.secret`，复制它到`参数值`。

`server.secret`需要说明一下，这个`参数值`很重要，作用是让我们的`Server`端连接`manager-api`。`server.secret`是每次从零部署manager模块时，会自动随机生成的密钥。

如果你的`xiaozhi-server`目录没有`data`，你需要创建`data`目录。
如果你的`data`下面没有`.config.yaml`文件，你可以把`xiaozhi-server`目录下的`config_from_api.yaml`文件复制到`data`，并重命名为`.config.yaml`

复制`参数值`后，打开`xiaozhi-server`下的`data`目录的`.config.yaml`文件。此刻你的配置文件内容应该是这样的：

```
manager-api:
  url: http://127.0.0.1:8202/xiaozhi
  secret: 你的server.secret值
```

把你刚才从`小智泡泡系统`复制过来的`server.secret`的`参数值`复制到`.config.yaml`文件里的`secret`里。

类似这样的效果
```
manager-api:
  url: http://127.0.0.1:8202/xiaozhi
  secret: 12345678-xxxx-xxxx-xxxx-123456789000
```

## 5.运行项目

```
# 确保在xiaozhi-server目录下执行
conda activate xiaozhi-bubble-server
python app.py
```

如果你能看到，类似以下日志,则是本项目服务启动成功的标志。

```
从API读取配置
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-Websocket地址是    ws://26.26.26.1:8200/xiaozhi/v1/
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-=======上面的地址是websocket协议地址，请勿用浏览器访问=======
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-如想测试websocket请用谷歌浏览器打开test目录下的test_page.html
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-=============================================================

251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-正在启动HTTP服务器，地址: 0.0.0.0:8203
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-HTTP服务器启动成功!
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-设备消息API: http://0.0.0.0:8203/api/device/send-message
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-设备状态API: http://0.0.0.0:8203/api/device/status
```



