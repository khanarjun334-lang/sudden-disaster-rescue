# SuddenDisasterRescue - 突发灾害救援系统后端

## 项目简介

SuddenDisasterRescue 是突发灾害救援系统的核心后端服务，基于 **Spring Boot 2.7** 开发。采用单体架构，集成了用户认证、灾情管理、任务调度、消息推送等核心功能，为前端 (Vue) 和移动端 (微信小程序) 提供 API 支持。

## 技术栈

- **核心框架**: Spring Boot 2.7.18, JDK 1.8
- **数据库**: MySQL 8.0
- **ORM 框架**: MyBatis, Hibernate (部分)
- **缓存**: Redis
- **消息队列**: RabbitMQ (用于消息通知解耦)
- **安全认证**: Sa-Token (JWT)
- **API 文档**: SpringDoc (Swagger 3)
- **工具库**: Lombok, HuTool
- **第三方服务**: 阿里云 SMS, 微信小程序 API

## 目录结构

```
SuddenDisasterRescue/
├── src/
│   ├── main/
│   │   ├── java/com/niit/qgj/
│   │   │   ├── common/          # 通用类 (Result, ExceptionHandler)
│   │   │   ├── config/          # 配置类 (WebMvc, Cors, RabbitMQ, Swagger)
│   │   │   ├── controller/      # 控制器层
│   │   │   ├── dao/             # 数据访问层接口
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── entity/          # 实体类
│   │   │   ├── mapper/          # MyBatis Mapper 接口
│   │   │   ├── notify/          # 消息通知模块
│   │   │   ├── service/         # 业务逻辑层
│   │   │   ├── sms/             # 短信服务
│   │   │   └── SDRApplication.java # 启动类
│   │   └── resources/
│   │       ├── mapper/          # MyBatis XML 映射文件
│   │       ├── application.yml  # 核心配置文件
│   │       └── ...
│   └── test/                    # 单元测试
├── pom.xml                      # Maven 依赖配置
└── README.md                    # 项目说明
```

## 环境要求

- **JDK**: 1.8+
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **Redis**: 5.0+
- **RabbitMQ**: 3.8+

## 快速开始

### 1. 数据库准备

1. 创建数据库 `SuddenDisasterRescue`。
2. 导入 SQL 脚本 (如有) 或允许 Hibernate 自动生成表结构 (当前配置 `ddl-auto: none`，需手动导入表结构)。
3. 确保 MySQL 服务运行在 localhost:3306，账号 `root`，密码 `root` (可在配置文件修改)。

### 2. 中间件配置

- **Redis**: 启动 Redis 服务 (默认 localhost:6379，密码 `jinq123`)。
- **RabbitMQ**: 启动 RabbitMQ 服务。

### 3. 修改配置

编辑 `src/main/resources/application.yml`，根据本地环境修改以下配置：
- `spring.datasource`: 数据库连接信息
- `spring.redis`: Redis 连接信息
- `aliyun.sms`: 阿里云短信配置 (AccessKey 等)
- `wechat.mp`: 微信小程序配置 (AppID, Secret)

### 4. 编译与运行

```bash
# 编译项目
mvn clean package -DskipTests

# 运行项目
java -jar target/SuddenDisasterRescue-0.0.1-SNAPSHOT.jar
```

或者在 IDE (IntelliJ IDEA, Eclipse) 中直接运行 `SDRApplication.java`。

### 5. 访问文档

启动成功后，访问 Swagger UI 文档：
`http://localhost:8080/swagger-ui.html`

## 核心模块说明

- **Auth**: 基于 Sa-Token 实现的多端登录 (账号密码、手机验证码、微信一键登录)。
- **Disaster**: 灾情事件与报告的 CRUD。
- **Task**: 救援任务的分配与状态流转。
- **Notify**: 基于 RabbitMQ + WebSocket + SMS 的多渠道消息通知系统。

## 贡献指南

1. Fork 本仓库
2. 创建特性分支
3. 提交代码
4. 发起 Pull Request
