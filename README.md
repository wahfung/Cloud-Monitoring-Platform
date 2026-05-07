# 华为云监控平台

华为云主机与PostgreSQL数据库监控系统，提供实时资源监控、告警管理等功能。

## 技术栈

- **Frontend**: Vue 3 + Element Plus + ECharts + Pinia
- **Backend**: Spring Boot 3 + Spring Security + JPA
- **Database**: PostgreSQL 15

## 启动指南

### 后端启动

1. 进入 `backend` 目录
2. 确保 PostgreSQL 数据库已启动并配置好连接信息
3. 执行构建与启动：

```bash
cd backend
mvn clean package -DskipTests
java -jar target/*.jar
```

### 前端启动

1. 进入 `frontend` 目录
2. 安装依赖并启动：

```bash
cd frontend
npm install
npm run dev
```

## 服务地址

| 服务     | 地址                                  |
| -------- | ------------------------------------- |
| 前端界面 | http://localhost:3000                 |
| 后端API  | http://localhost:8080                 |
| API文档  | http://localhost:8080/swagger-ui.html |
| 数据库   | localhost:5432                        |

## 测试账号

| 角色   | 用户名   | 密码   |
| ------ | -------- | ------ |
| 管理员 | admin    | 123456 |
| 运维   | operator | 123456 |
| 只读   | viewer   | 123456 |

## 功能模块

### 监控概览

- 资源统计卡片（主机数、数据库数、告警数）
- CPU/内存使用率趋势图
- 数据库连接数柱状图
- 最近告警列表

### 主机管理

- 主机列表（支持搜索、状态筛选、地域筛选）
- 主机详情（基本信息、资源配置、实时指标、监控趋势）
- CPU/内存/磁盘使用率可视化

### 数据库管理

- PostgreSQL实例列表
- 数据库详情（连接信息、性能指标、QPS/TPS）
- 存储使用、IOPS监控

### 告警中心

- 告警统计（严重/警告/提示/已解决）
- 告警列表（支持状态筛选、级别筛选）
- 告警处理功能

## 项目结构

```
616/
├── backend/                 # Spring Boot后端
│   ├── src/main/java/com/monitor/
│   │   ├── config/         # 配置类
│   │   ├── controller/     # 控制器
│   │   ├── dto/           # 数据传输对象
│   │   ├── entity/        # 实体类
│   │   ├── repository/    # 数据访问层
│   │   ├── security/      # 安全配置
│   │   └── service/       # 业务逻辑
│   └── pom.xml
├── frontend/               # Vue 3前端
│   ├── src/
│   │   ├── api/           # API接口
│   │   ├── assets/        # 静态资源
│   │   ├── components/    # 组件
│   │   ├── router/        # 路由
│   │   ├── stores/        # 状态管理
│   │   ├── utils/         # 工具函数
│   │   └── views/         # 页面
│   └── nginx.conf
```

## 数据说明

系统启动时自动初始化以下演示数据：

- 8台华为云ECS主机（分布在华北、华东、华南三个地域）
- 5个PostgreSQL数据库实例（主库、从库、分析库、日志库、测试库）
- 7条告警记录（含活跃告警和已解决告警）
- 24小时监控指标历史数据
