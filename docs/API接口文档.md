# API 接口文档

当前版本的接口范围与 [主要接口文档](主要接口文档.md) 保持一致。

## 服务边界

| 服务 | 职责 |
|------|------|
| gateway-service | 统一路由、鉴权入口 |
| auth-service | 登录、用户、成员、权限、评审、基线 |
| project-service | 产品、项目、里程碑、分支、审计、追溯概览 |
| requirement-service | 需求、测试用例、缺陷 |

## 前端请求约定

- 基础路径：`/api/v2`
- 认证头：`Authorization: Bearer <token>`
- 错误响应：`{"detail":"..."}` 或校验错误数组
- 前端开发代理：Vite 将 `/api/v2/` 代理到 Gateway

## 详细接口

详见 [主要接口文档](主要接口文档.md) 与 [API Endpoints Checklist](API-ENDPOINTS-CHECKLIST.md)。
