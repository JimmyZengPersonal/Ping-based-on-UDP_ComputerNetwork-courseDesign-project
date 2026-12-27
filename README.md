# 计算机网络课程设计：基于 UDP 的 Ping

用 Java 实现的 UDP 版 ping 程序，包含服务器端 `PingServer` 和客户端 `PingClient`。服务器模拟会丢包、有延迟的网络环境，客户端发送 10 个 Ping 请求并统计 RTT 与丢包率。

## 功能说明

**服务器端 `PingServer`**

- 监听 UDP 8888 端口，每收到一个请求就开一个线程处理，可同时服务多个客户端
- 在控制台打印收到的请求内容
- 以 20% 的概率模拟丢包（直接丢弃请求、不回复）
- 对未丢弃的请求随机延迟 0~1000 ms 后，回复 `Reply: <请求内容>`

**客户端 `PingClient`**

- 向 `localhost:8888` 发送 10 个请求，报文格式为 `PingUDP <序号> <时间戳>`
- 每个请求最多等待 1 秒应答，超时记为丢失，收到应答后立即发下一个
- 统计并输出 Sent / Received / Lost / Packet Loss / Min RTT / Max RTT / Average RTT

## 目录结构

```
.
├── README.md
├── 1-编程实现基于UDP的PING（分组完成）.doc    # 课程设计任务书
├── 计算机网络课程设计报告.docx                # 课程设计报告
└── src
    ├── PingServer.java                        # 服务器端源码
    ├── PingClient.java                        # 客户端源码
    ├── PingServer.class                       # 编译好的字节码，可直接运行
    ├── PingServer$RequestHandler.class
    └── PingClient.class
```

## 运行方式

环境要求：JDK 17 及以上（`src` 下的 `.class` 为 Java 17 字节码）。

在项目根目录打开两个终端：

```bash
# 终端 1：启动服务器
java -cp src PingServer
```

```bash
# 终端 2：运行客户端
java -cp src PingClient
```

修改源码后重新编译：

```bash
javac -encoding UTF-8 -d src src/PingServer.java src/PingClient.java
```

> 服务器端口与客户端目标主机当前使用源码顶部常量 `DEFAULT_PORT = 8888`、`DEFAULT_HOST = "localhost"`，如需改动请修改后重新编译。
