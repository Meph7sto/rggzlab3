# cloudys

需求工程管理平台，基于 Spring Boot 3、Spring Cloud、PostgreSQL 和 Vue 3。

## 技术栈

| 组件 | 选型 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.4.x + Spring Cloud 2024.x | Java 17+ |
| 网关 | Spring Cloud Gateway | 统一入口 |
| 服务注册 | Eureka | 服务注册与发现 |
| 远程调用 | Spring Cloud OpenFeign | 微服务间 HTTP 调用 |
| 数据库 | Spring Data JPA + Flyway | ORM + 数据库迁移 |
| 安全 | Spring Security + JWT | HS256 |
| 前端 | Vue 3 + Vite | Beta 工作台 |
| 构建 | Maven 多模块 | 统一依赖管理 |

## 快速开始

### 环境要求

- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- Node.js 20+ (仅前端本地开发需要)

### 启动开发环境

```bash
./start-all.ps1
```

默认宿主机端口：

| 组件 | 端口 |
|------|------|
| Gateway | 25698 |
| Frontend | 25699 |
| PostgreSQL | 25700 |
| Eureka | 25701 |
| Auth | 25704 |
| Project | 25705 |
| Requirement | 25706 |
| Adminer | 25708 |

如需调整，可编辑 `.env` 中的 `HOST_*_PORT` 变量。

### 编译

```bash
mvn clean compile -DskipTests
```

## 实验二基础与实验三测试

实验三应在实验二前置架构能力基础上测试完整分布式系统。仓库已补充：

- Nginx 负载均衡配置：`deploy/lab2/nginx/`
- Redis 7.2 + Jedis 示例：`experiments/lab2-redis-jedis/`
- Sharding-JDBC 分库分表示例：`experiments/lab2-sharding-jdbc/`
- 三虚拟机测试说明：`docs/实验三基于实验二的实施说明.md`

当前分支是低性能 baseline，对比说明见 `docs/性能测试Baseline分支说明.md`。

压测入口建议使用 master 节点 Nginx 地址：

```bash
TEST_TYPE=load bash deploy/perf/run-perf-test.sh http://<master-ip>
```

### 手动启动服务

```bash
mvn -pl services/eureka-service spring-boot:run
mvn -pl services/auth-service spring-boot:run
mvn -pl services/project-service spring-boot:run
mvn -pl services/requirement-service spring-boot:run
mvn -pl services/gateway-service spring-boot:run
```

前端本地开发：

```bash
cd frontend
npm install
npm run dev
```

## 微服务

| 服务 | 容器内端口 | spring.application.name | 数据库 |
|------|------------|-------------------------|--------|
| eureka-service | 8888 | eureka-service | 无 |
| gateway-service | 8008 | gateway-service | 无 |
| auth-service | 8001 | auth-service | PostgreSQL |
| project-service | 8002 | project-service | PostgreSQL |
| requirement-service | 8003 | requirement-service | PostgreSQL |

## 项目结构

```text
cloudys/
├── common/
│   ├── common-core/
│   ├── common-dto/
│   └── common-security/
├── services/
│   ├── eureka-service/
│   ├── gateway-service/
│   ├── auth-service/
│   ├── project-service/
│   ├── requirement-service/
│   ├── full-link-tests/
│   └── api-compatibility-tests/
├── frontend/
├── deploy/
├── docker-compose.yml
├── docker-compose.dev.yml
└── pom.xml
```

## Gateway 路由

| 前缀 | 目标服务 |
|------|----------|
| `/api/v2/auth/**` | auth-service |
| `/api/v2/permission/**` | auth-service |
| `/api/v2/manage/**` | project-service |
| `/api/v2/product/**` | project-service |
| `/api/v2/requirements/**` | requirement-service |

## 测试用户

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin | super_admin |
| test | test | super_admin |

## 测试

```bash
mvn test
mvn test -pl services/gateway-service
mvn test -pl services/full-link-tests
mvn test -pl services/api-compatibility-tests

cd frontend
npm run build
```

## 文档

- [API 接口文档](docs/API接口文档.md)
- [主要接口文档](docs/主要接口文档.md)
- [API Endpoints Checklist](docs/API-ENDPOINTS-CHECKLIST.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Kubernetes Redeploy Runbook](docs/CLOUDYS-VM-K8S-REDEPLOY-RUNBOOK.md)
- [实验三基于实验二的实施说明](docs/实验三基于实验二的实施说明.md)
