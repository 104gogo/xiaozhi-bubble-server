# xiaozhi-bubble-server (Xiaozhi Bubble System)

## Project Introduction

[【Open Source】Your Second Xiaozhi Server - Xiaozhi Bubble System](https://www.bilibili.com/video/BV17YsGz1EWB)

xiaozhi-bubble-server (Xiaozhi Bubble System) is a meta-project that is modified and extended based on the [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server) project. Thanks to the contributors of the xiaozhi-esp32-server project for their dedication.

### Project Features

- **Meta-Project/Base Project**: This project is an extensible basic framework. You can add your own functional modules on top of it.
- **AI-Driven Development**: By utilizing AI technology and the basic architecture of this project, you can quickly develop your own applications.
- **Modular Design**: The project adopts a modular design, facilitating functional expansion and maintenance.
- **Supporting Hardware**: It needs to be used in conjunction with the `feat/bubble-server-open` branch of my forked [xiaozhi-esp32](https://github.com/104gogo/xiaozhi-esp32) project.

### Technical Exchange

Author: [空白泡泡糖果](https://space.bilibili.com/3546810853362135)
Xiaozhi Bubble System Exchange Group: 1067997159

## Functional Features

### Implemented Basic Functions

- **Device Connection Management**: Supports stable connection and communication with Xiaozhi devices.
- **Device Status Monitoring**: View the online status and basic information of Xiaozhi devices in real-time within the system.
- **Multi-Device Management**: Supports managing multiple Xiaozhi devices simultaneously with unified configuration and monitoring.
- **Remote Device Control**:
  - Adjust device volume online.
  - Adjust device screen brightness online.

### Planned Features

- **MQTT Support**: Integrate MQTT protocol to enhance communication capabilities between devices.
- **Video Functions**: Support video stream transmission and processing.
- **Recording Function**: Provide audio recording and storage functionality.
- **Intercom Function**: Implement bidirectional voice communication between devices.

# User Guide

## Running

### 1. Install MySQL Database

If MySQL is already installed locally, you can create a database named `xiaozhi_bubble_server` directly.

```sql
CREATE DATABASE xiaozhi_bubble_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

If you don't have MySQL, you can install it via Docker:

```
docker run --name xiaozhi-bubble-server-db -e MYSQL_ROOT_PASSWORD=123456 -p 3307:3306 -e MYSQL_DATABASE=xiaozhi_bubble_server -e MYSQL_INITDB_ARGS="--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci" -e TZ=Asia/Shanghai -d mysql:latest
```

### 2. Install Redis

If you don't have Redis, you can install it via Docker:

```
docker run --name xiaozhi-bubble-server-redis -d -p 6380:6379 redis
```

## 3. Run the manager-api program

3.1 Install JDK21 and set the JDK environment variables.

3.2 Install Maven and set the Maven environment variables.

3.3 Use the VS Code IDE and install the necessary Java environment plugins.

3.4 Load the `manager-api` module in VS Code.

Configure the database connection information in `src/main/resources/application-dev.yml`:

```
spring:
  datasource:
    username: root
    password: 123456
```

Configure the Redis connection information in `src/main/resources/application-dev.yml`:

```
spring:
    data:
      redis:
        host: localhost
        port: 6380
        password:
        database: 0
```

3.5 Run the main program.

This is a SpringBoot project. The startup command is:

```
cd main/manager-api
mvn spring-boot:run
```

When you see the output logs, it means your `manager-api` has started successfully.

```
2025-xx-xx 22:11:12.445 [main] INFO  c.a.d.s.b.a.DruidDataSourceAutoConfigure - Init DruidDataSource
2025-xx-xx 21:28:53.873 [main] INFO  xiaozhi.AdminApplication - Started AdminApplication in 16.057 seconds (process running for 17.941)
http://localhost:8202/xiaozhi/doc.html
```

### 4. Run the manager-web program

4.1 Install Node.js.

4.2 Load the `manager-web` module in VS Code.

Enter the `manager-web` directory in the terminal:

```
npm install
```

Then start it:

```
npm run serve
```

Please note: if your `manager-api` interface is not at `http://localhost:8202`, please modify the path in `main/manager-web/.env.development` during development.

After successful execution, use a browser to open the "Xiaozhi Bubble System" at the link: http://127.0.0.1:8201 and register the first user. The first user is the super administrator; subsequent users are regular users. Regular users can only bind devices and configure agents; super administrators can manage users, configure parameters, and more.

### 5. Install Python Environment

This project uses `conda` to manage dependency environments. If it is inconvenient to install `conda`, you will need to install `libopus` and `ffmpeg` according to your actual operating system.

If you decide to use `conda`, execute the following commands after installation.

**Important Note!** Windows users can install `Anaconda` to manage environments. After installing `Anaconda`, search for "anaconda" in the "Start" menu, find `Anaconda Prompt`, and run it as an administrator.

```
conda remove -n xiaozhi-bubble-server --all -y
conda create -n xiaozhi-bubble-server python=3.10 -y
conda activate xiaozhi-bubble-server

# Add Tsinghua mirror channels
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/pkgs/main
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/pkgs/free
conda config --add channels https://mirrors.tuna.tsinghua.edu.cn/anaconda/cloud/conda-forge

conda install libopus -y
conda install ffmpeg -y
```

Please note that the above commands should not be executed all at once. Execute them step-by-step and check the output logs after each step to ensure success.

### 6. Install Project Dependencies

First, download the project source code.

```
# Continue using the conda environment
conda activate xiaozhi-bubble-server
# Enter your project root directory, then enter main/xiaozhi-server
cd main/xiaozhi-server
pip config set global.index-url https://mirrors.aliyun.com/pypi/simple/
pip install -r requirements.txt
```

### 7. Configure Project Files

Log in to the Xiaozhi Bubble System with a super administrator account, find `Parameter Management` (参数管理) in the top menu, and find the first item in the list where the parameter code is `server.secret`. Copy its `Parameter Value` (参数值).

A note on `server.secret`: This `Parameter Value` is very important as it allows our `Server` end to connect to `manager-api`. `server.secret` is a key automatically generated randomly every time the manager module is deployed from scratch.

If your `xiaozhi-server` directory does not have a `data` folder, you need to create one.
If there is no `.config.yaml` file under `data`, you can copy the `config_from_api.yaml` file from the `xiaozhi-server` directory into `data` and rename it to `.config.yaml`.

After copying the `Parameter Value`, open the `.config.yaml` file in the `xiaozhi-server/data` directory. Your configuration file should currently look like this:

```
manager-api:
  url: http://127.0.0.1:8202/xiaozhi
  secret: your_server.secret_value
```

Paste the `server.secret` `Parameter Value` you copied from the "Xiaozhi Bubble System" into the `secret` field in the `.config.yaml` file.

Example effect:

```
manager-api:
  url: http://127.0.0.1:8202/xiaozhi
  secret: 12345678-xxxx-xxxx-xxxx-123456789000
```

## 5. Run the Project

```
# Ensure you are executing in the xiaozhi-server directory
conda activate xiaozhi-bubble-server
python app.py
```

If you see logs similar to the following, it is a sign that the project service has started successfully.

```
Reading configuration from API
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-Websocket address is    ws://26.26.26.1:8200/xiaozhi/v1/
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-======= The address above is the websocket protocol address, please do not access via browser =======
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-To test websocket, please use Google Chrome to open test_page.html in the test directory
251022 22:20:49[0.7.6-00000000000000][__main__]-INFO-=============================================================

251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-Starting HTTP server, address: 0.0.0.0:8203
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-HTTP server started successfully!
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-Device Message API: http://0.0.0.0:8203/api/device/send-message
251022 22:20:49[0.7.6-00000000000000][core.http_server]-INFO-Device Status API: http://0.0.0.0:8203/api/device/status
```
