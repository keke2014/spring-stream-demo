# Spring Boot 流式API项目

这是一个基于Spring Boot和WebFlux的流式API示例项目，演示了如何创建实时数据流API。

## 项目特性

- ✅ **Server-Sent Events (SSE)** - 实时事件推送
- ✅ **JSON流** - 应用程序/流+json格式的数据流
- ✅ **响应式编程** - 基于Reactor的异步处理
- ✅ **类型过滤** - 按数据类型过滤流
- ✅ **批量数据** - 批量数据获取
- ✅ **CORS支持** - 跨域资源共享
- ✅ **健康检查** - 应用程序监控端点
- ✅ **可视化测试页面** - 内置的Web测试界面

## 项目结构

```
src/
├── main/
│   ├── java/com/example/streaming/
│   │   ├── StreamingApiApplication.java     # 主应用程序类
│   │   ├── config/
│   │   │   └── WebConfig.java               # Web配置类
│   │   ├── controller/
│   │   │   └── StreamingController.java     # 流式API控制器
│   │   ├── model/
│   │   │   └── DataEvent.java               # 数据事件模型
│   │   └── service/
│   │       └── StreamingDataService.java    # 数据流服务
│   └── resources/
│       ├── application.yml                  # 应用程序配置
│       └── static/
│           └── index.html                   # 测试页面
└── test/
    └── java/                               # 测试代码目录
```

## 快速开始

### 前置要求

- Java 17+
- Maven 3.6+

### 运行应用程序

1. **克隆并进入项目目录**
   ```bash
   cd streaming-api
   ```

2. **编译项目**
   ```bash
   mvn clean compile
   ```

3. **启动应用程序**
   ```bash
   mvn spring-boot:run
   ```

4. **访问测试页面**
   
   在浏览器中打开：http://localhost:8080

## API端点

### 1. Server-Sent Events (SSE)

**无限数据流**
```
GET /api/streaming/events?interval=1
Content-Type: text/event-stream
```

**按类型过滤的数据流**
```
GET /api/streaming/events/type/{type}?interval=1
Content-Type: text/event-stream
支持的类型: INFO, WARNING, ERROR, SUCCESS
```

### 2. JSON流

**有限数量的数据流**
```
GET /api/streaming/json-stream?limit=10&interval=1
Content-Type: application/x-ndjson
```

**批量数据**
```
GET /api/streaming/batch?size=5
Content-Type: application/x-ndjson
```

### 3. 单个数据事件

```
GET /api/streaming/single
Content-Type: application/json
```

### 4. 工具端点

**健康检查**
```
GET /api/streaming/health
```

**获取支持的数据类型**
```
GET /api/streaming/types
```

## 使用示例

### JavaScript中使用SSE

```javascript
// 连接到SSE流
const eventSource = new EventSource('/api/streaming/events?interval=2');

eventSource.onmessage = function(event) {
    const data = JSON.parse(event.data);
    console.log('收到数据:', data);
};

eventSource.onerror = function(event) {
    console.error('连接错误:', event);
};

// 关闭连接
eventSource.close();
```

### 使用Fetch API处理JSON流

```javascript
fetch('/api/streaming/json-stream?limit=5&interval=1')
    .then(response => response.body)
    .then(body => {
        const reader = body.getReader();
        const decoder = new TextDecoder();
        
        function readStream() {
            reader.read().then(({ done, value }) => {
                if (done) {
                    console.log('流结束');
                    return;
                }
                
                const text = decoder.decode(value);
                const lines = text.split('\n').filter(line => line.trim());
                
                lines.forEach(line => {
                    try {
                        const data = JSON.parse(line);
                        console.log('收到数据:', data);
                    } catch (e) {
                        // 忽略解析错误
                    }
                });
                
                readStream();
            });
        }
        
        readStream();
    });
```

### 使用cURL测试

```bash
# 测试健康检查
curl http://localhost:8080/api/streaming/health

# 获取单个事件
curl http://localhost:8080/api/streaming/single

# 测试SSE流（Ctrl+C停止）
curl -N http://localhost:8080/api/streaming/events?interval=2

# 获取批量数据
curl http://localhost:8080/api/streaming/batch?size=3
```

## 配置说明

### application.yml主要配置

```yaml
spring:
  application:
    name: streaming-api
  server:
    port: 8080                              # 服务器端口
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss        # 日期格式
    time-zone: Asia/Shanghai                # 时区

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics        # 开放的管理端点

logging:
  level:
    com.example.streaming: DEBUG            # 日志级别
```

## 数据模型

### DataEvent

```json
{
  "id": 1,
  "message": "系统运行正常",
  "type": "INFO",
  "timestamp": "2025-09-05 01:32:30"
}
```

**字段说明:**
- `id`: 唯一标识符
- `message`: 事件消息内容
- `type`: 事件类型 (INFO, WARNING, ERROR, SUCCESS)
- `timestamp`: 事件发生时间

## 技术栈

- **Spring Boot 3.2.0** - 应用程序框架
- **Spring WebFlux** - 响应式Web框架
- **Reactor** - 响应式编程库
- **Jackson** - JSON序列化/反序列化
- **Maven** - 项目管理工具

## 监控和健康检查

应用程序包含Spring Boot Actuator端点：

- **健康检查**: http://localhost:8080/actuator/health
- **应用信息**: http://localhost:8080/actuator/info
- **应用指标**: http://localhost:8080/actuator/metrics

## 开发注意事项

1. **线程安全**: 所有的流式操作都是线程安全的
2. **背压处理**: Reactor自动处理背压情况
3. **资源管理**: 客户端断开连接时自动清理资源
4. **错误处理**: 包含完善的错误处理机制
5. **CORS支持**: 支持跨域请求

## 扩展建议

1. **数据持久化**: 集成数据库存储历史数据
2. **消息队列**: 集成Redis/RabbitMQ处理大量数据
3. **认证授权**: 添加Spring Security
4. **监控告警**: 集成Micrometer和Prometheus
5. **API文档**: 集成Swagger/OpenAPI
6. **容器化**: 添加Docker支持

## 故障排除

### 常见问题

1. **端口被占用**
   ```bash
   # 查看端口占用
   lsof -i :8080
   # 或修改application.yml中的端口
   ```

2. **SSE连接断开**
   - 检查网络连接
   - 检查浏览器对SSE的支持
   - 检查防火墙设置

3. **JSON解析错误**
   - 确保Content-Type正确
   - 检查数据格式

### 日志查看

应用程序日志会显示在控制台，可以根据日志信息排查问题。

---

**项目作者**: Spring Boot 流式API示例
**创建时间**: 2025-09-05
**Spring Boot版本**: 3.2.0