# Cloudys 故障排除指南

## Pod 启动问题

### Pod Pending

```bash
kubectl describe pod <pod-name> -n cloudys
```

常见原因：

- 节点资源不足
- PVC 未绑定
- NFS 不可达
- 镜像未导入当前节点

### CrashLoopBackOff

```bash
kubectl logs <pod-name> -n cloudys --previous
```

重点检查：

- 数据库连接配置
- JWT 密钥是否一致且长度足够
- Eureka 地址是否可达
- Flyway 迁移是否失败

## Eureka 注册问题

```bash
kubectl get pods -n cloudys -l app=eureka-service
kubectl logs -n cloudys <service-pod> | Select-String eureka
```

确认 `spring.application.name` 与 Gateway/Feign 配置中的服务名一致。

## Gateway 路由问题

### 503 Service Unavailable

- 目标服务未注册到 Eureka
- 目标服务健康检查失败
- Gateway 路由中的 `lb://service-name` 与应用名不一致

### 401 Unauthorized

- 请求未携带 `Authorization: Bearer <token>`
- Token 已过期
- Gateway 与 auth-service 的 JWT 密钥不一致

## 数据库问题

### 连接失败

```bash
kubectl get pods -n cloudys -l app=postgresql
kubectl get secret postgres-secret -n cloudys -o yaml
```

确认 `POSTGRES_USER`、`POSTGRES_PASSWORD`、`POSTGRES_DB` 与 JDBC URL 一致。

### Flyway 失败

```bash
kubectl logs -n cloudys <service-pod> | Select-String flyway
```

如果旧环境运行过已删除的历史迁移，需要先备份数据库，再执行清理或 `flyway repair`。

## 前端代理问题

登录请求返回 `405` 通常说明前端静态服务器没有把 `/api/v2/` 代理到 Gateway。

验证：

```bash
curl -i -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' \
  http://localhost:25699/api/v2/auth/login
```

正确情况应返回登录结果或认证错误，不应返回静态服务器的 `405`。

## 镜像构建问题

```bash
mvn clean package -DskipTests
docker build -f deploy/docker/Dockerfile.auth .
```

若 Kubernetes 使用本地镜像，必须在所有可能调度到的节点导入镜像 tar。
