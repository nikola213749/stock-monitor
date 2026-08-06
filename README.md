# 📈 股票监视统计系统 (Stock Monitor)

基于 **Spring Boot 3.2** + **MySQL** + **WebSocket** 的实时股票监视统计系统，适合作为Java后端面试项目。

## 🎯 核心功能

| 功能 | 说明 |
|------|------|
| 🔄 **实时数据** | 通过新浪财经API免费获取A股实时行情 |
| 💾 **数据持久化** | MySQL/H2存储股票基本信息和历史价格 |
| 🔌 **WebSocket推送** | 实时推送价格变动到前端，无需轮询 |
| 🔔 **价格预警** | 支持价格突破、涨跌幅超阈值等多种预警 |
| 📊 **统计分析** | 均线(MA5/MA10/MA20)、波动率、振幅等指标 |
| ⏰ **智能调度** | 仅交易时间自动采集，非交易时间休眠 |

## 🛠 技术栈

- **Spring Boot 3.2** - 核心框架
- **Spring Data JPA** - ORM框架
- **Spring WebSocket** - 实时通信
- **Spring Scheduling** - 定时任务
- **OkHttp** - HTTP客户端（调用外部API）
- **H2 / MySQL** - 数据库（H2开发，MySQL生产）
- **Lombok** - 代码简化
- **JUnit 5** - 单元测试

## 📁 项目结构

```
stock-monitor/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/stockmonitor/
    │   │   ├── StockMonitorApplication.java    # 启动类
    │   │   ├── config/
    │   │   │   ├── WebSocketConfig.java         # WebSocket配置
    │   │   │   ├── AsyncConfig.java             # 异步线程池配置
    │   │   │   └── RestTemplateConfig.java      # HTTP客户端配置
    │   │   ├── entity/
    │   │   │   ├── Stock.java                   # 股票实体
    │   │   │   ├── StockPrice.java              # 价格记录实体
    │   │   │   └── PriceAlert.java              # 预警实体
    │   │   ├── repository/
    │   │   │   ├── StockRepository.java         # 股票DAO
    │   │   │   ├── StockPriceRepository.java    # 价格DAO
    │   │   │   └── PriceAlertRepository.java    # 预警DAO
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java             # 统一响应格式
    │   │   │   ├── StockDTO.java                # 股票传输对象
    │   │   │   └── PriceAlertDTO.java           # 预警传输对象
    │   │   ├── service/
    │   │   │   ├── StockDataFetcher.java        # 数据采集接口(策略模式)
    │   │   │   ├── StockService.java            # 股票服务接口
    │   │   │   ├── StockPriceService.java       # 价格服务接口
    │   │   │   ├── AlertService.java            # 预警服务接口
    │   │   │   └── impl/
    │   │   │       ├── SinaFinanceDataFetcher.java  # 新浪财经实现
    │   │   │       ├── StockServiceImpl.java
    │   │   │       ├── StockPriceServiceImpl.java
    │   │   │       └── AlertServiceImpl.java
    │   │   ├── controller/
    │   │   │   ├── StockController.java         # 股票管理API
    │   │   │   ├── AlertController.java         # 预警管理API
    │   │   │   └── StatisticsController.java    # 统计查询API
    │   │   ├── websocket/
    │   │   │   └── StockWebSocketHandler.java   # WebSocket处理器
    │   │   ├── scheduler/
    │   │   │   └── StockDataScheduler.java      # 定时采集调度器
    │   │   └── exception/
    │   │       ├── BusinessException.java       # 业务异常
    │   │       └── GlobalExceptionHandler.java  # 全局异常处理
    │   └── resources/
    │       ├── application.yml                  # 应用配置
    │       ├── db/schema.sql                    # 数据库初始化脚本
    │       └── static/index.html                # 监控面板前端页面
    └── test/java/com/stockmonitor/
        └── StockMonitorApplicationTests.java    # 单元测试
```

## 🚀 快速启动

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- (可选) MySQL 8.0+

### 2. 启动方式

**方式一：使用H2内存数据库（零配置，推荐演示）**
```bash
cd stock-monitor
mvn spring-boot:run
```

**方式二：使用MySQL**
```bash
# 先创建数据库
mysql -u root -p -e "CREATE DATABASE stock_monitor CHARACTER SET utf8mb4;"

# 指定mysql配置启动
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

### 3. 访问地址
- 🖥 监控面板: http://localhost:8080
- 📡 REST API: http://localhost:8080/api
- 🔌 WebSocket: ws://localhost:8080/ws/stock
- 🗄 H2控制台: http://localhost:8080/h2-console (H2模式下)

## 📡 API 接口一览

### 股票管理
```
GET    /api/stocks              # 获取所有股票概览（含最新价）
GET    /api/stocks/list         # 获取监控列表
GET    /api/stocks/{code}       # 获取股票详情（含均线等指标）
POST   /api/stocks              # 添加股票 {"code","name","market","industry"}
DELETE /api/stocks/{id}         # 移除股票
GET    /api/stocks/search?keyword=茅台  # 搜索股票
```

### 统计查询
```
GET    /api/statistics/{code}/latest                  # 最新价格
GET    /api/statistics/{code}/history?start=...&end=.. # 历史价格
GET    /api/statistics/{code}/recent?count=20          # 最近N条
GET    /api/statistics/{code}/indicators?start=...&end=.. # 统计指标
GET    /api/statistics/overview                        # 全市场概览
```

### 价格预警
```
GET    /api/alerts                    # 所有启用预警
GET    /api/alerts/stock/{code}       # 某股票预警
POST   /api/alerts                    # 创建预警
PUT    /api/alerts/{id}               # 更新预警
DELETE /api/alerts/{id}               # 删除预警
```

## 🎨 设计亮点（面试加分项）

1. **策略模式**: `StockDataFetcher` 接口 + `SinaFinanceDataFetcher` 实现，方便切换数据源
2. **观察者模式**: WebSocket广播机制，实时通知所有客户端
3. **线程安全**: `ConcurrentHashMap` 管理WebSocket会话
4. **智能调度**: 仅A股交易时间采集数据，避免无效请求
5. **全局异常处理**: `@RestControllerAdvice` 统一异常格式化
6. **DTO分离**: 传输对象与实体分离，避免敏感字段泄露
7. **配置外部化**: 采集间隔、数据源类型等均可配置
8. **接口+实现**: 核心服务均有接口，体现面向接口编程
