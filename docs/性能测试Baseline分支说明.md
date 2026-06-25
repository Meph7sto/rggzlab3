# 性能测试 Baseline 分支说明

当前分支是实验三压测用的低性能 baseline，用于和优化后的 `main` 分支做对比。

## Baseline 取舍

本分支保持系统可运行，但刻意不做性能优化：

- `gateway-service`、`auth-service`、`project-service`、`requirement-service` 均为 1 副本。
- `gateway-service` 不配置 Pod 反亲和，不强制跨 worker 分布。
- Nginx 可使用 `cloudys-baseline-single.conf`，只代理到一个 worker 的 NodePort。
- 不接入 Redis 缓存到主业务链路。
- 不把 Sharding-JDBC 接入主业务库，仅保留实验二独立验证模块。
- 不调整数据库连接池、JVM 参数、缓存、索引或异步化策略。

## 部署方式

在 master 节点使用本分支的完整 K8s 清单部署：

```bash
bash deploy/scripts/deploy-k8s.sh
kubectl get pods -n cloudys -o wide
```

配置 baseline Nginx：

```bash
sudo cp deploy/lab2/nginx/proxy_params /etc/nginx/proxy_params
sudo cp deploy/lab2/nginx/cloudys-baseline-single.conf /etc/nginx/conf.d/cloudys.conf
sudo nginx -t
sudo systemctl reload nginx
```

压测入口仍然打到 master 上的 Nginx：

```bash
TEST_TYPE=smoke bash deploy/perf/run-perf-test.sh http://<master-ip>
TEST_TYPE=load bash deploy/perf/run-perf-test.sh http://<master-ip>
TEST_TYPE=stress bash deploy/perf/run-perf-test.sh http://<master-ip>
```

## 对比方式

建议先在本分支记录 baseline 指标，再切回 `main` 分支部署优化版本，使用完全相同的 k6 脚本、用户、数据规模和虚拟机资源重新测试。

重点对比：

- P95/P99 响应时间
- 请求吞吐量
- 错误率
- Pod CPU/内存
- Nginx upstream 分布
- worker 故障后的可用性
