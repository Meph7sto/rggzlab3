# Cloudys Kubernetes Redeploy Runbook

本文档覆盖当前保留的服务集合：PostgreSQL、Eureka、Gateway、auth-service、project-service、requirement-service、frontend-service。

## 1. 构建

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn clean package -DskipTests

cd frontend
npm install
npm run build
cd ..
```

## 2. 构建镜像

```bash
SERVICES='eureka-service gateway-service auth-service project-service requirement-service'

for svc in $SERVICES; do
  case "$svc" in
    eureka-service) df=Dockerfile.eureka ;;
    gateway-service) df=Dockerfile.gateway ;;
    auth-service) df=Dockerfile.auth ;;
    project-service) df=Dockerfile.project ;;
    requirement-service) df=Dockerfile.requirement ;;
  esac

  docker build --progress=plain \
    -t "cloudys/$svc:latest" \
    -f "deploy/docker/$df" \
    .
done
```

前端镜像按部署环境的 Dockerfile 构建，Nginx 只需要代理 `/api/v2/` 到 Gateway。

## 3. 导出与分发镜像

```bash
mkdir -p cloudys-image-tars
docker save \
  cloudys/eureka-service:latest \
  cloudys/gateway-service:latest \
  cloudys/auth-service:latest \
  cloudys/project-service:latest \
  cloudys/requirement-service:latest \
  cloudys/frontend-service:latest \
  -o cloudys-image-tars/cloudys-all-latest.tar

sha256sum cloudys-image-tars/cloudys-all-latest.tar
```

在每个可能调度 Pod 的节点执行：

```bash
ctr -n k8s.io images import cloudys-all-latest.tar
```

## 4. Apply 顺序

```bash
K=deploy/k8s-lite
kubectl apply -f "$K/00-namespace.yml"
kubectl apply -f "$K/10-jwt-secret.yml"
kubectl apply -f "$K/01-postgres-secret.yml"
kubectl apply -f "$K/01-postgres-configmap.yml"
kubectl apply -f "$K/01-postgres-pv-pvc.yml"
kubectl apply -f "$K/01-postgres-statefulset.yml"
kubectl apply -f "$K/02-eureka-service.yml"
kubectl apply -f "$K/04-auth-service.yml"
kubectl apply -f "$K/05-project-service.yml"
kubectl apply -f "$K/06-requirement-service.yml"
kubectl apply -f "$K/03-gateway-service.yml"
kubectl apply -f "$K/12-frontend-service.yml"
kubectl apply -f "$K/08-ingress.yml" || true
```

滚动重启：

```bash
for d in eureka-service auth-service project-service requirement-service gateway-service frontend-service; do
  kubectl rollout restart deployment/$d -n cloudys || true
  kubectl rollout status deployment/$d -n cloudys --timeout=240s || true
done
```

## 5. 验收命令

```bash
kubectl get pods,svc,deploy,statefulset,pvc -n cloudys -o wide
curl -i http://<frontend-host>/
curl -i http://<gateway-host>/actuator/health
curl -i http://<gateway-host>/api/v2/auth/me
```

期望：

- Cloudys Pod 均为 Running
- PostgreSQL PVC 为 Bound
- Gateway 健康检查为 UP
- 未认证访问受保护接口返回 401
- 前端页面可访问，登录请求能到达 Gateway
