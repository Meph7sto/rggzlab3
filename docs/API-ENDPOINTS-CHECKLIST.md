# API Endpoints Checklist

当前清单只覆盖保留的 Java 后端服务与 Vue 前端正在使用的业务路径。

## Auth Service

| # | Method | Path | Status |
|---|--------|------|--------|
| 1 | POST | `/api/v2/auth/login` | active |
| 2 | POST | `/api/v2/auth/register` | active |
| 3 | POST | `/api/v2/auth/logout` | active |
| 4 | GET | `/api/v2/auth/verify` | active |
| 5 | GET | `/api/v2/auth/me` | active |
| 6 | GET | `/api/v2/auth/profile` | active |
| 7 | PATCH | `/api/v2/auth/profile` | active |
| 8 | POST | `/api/v2/auth/change-password` | active |
| 9 | GET | `/api/v2/auth/users` | active |
| 10 | POST | `/api/v2/auth/users` | active |
| 11 | PATCH | `/api/v2/auth/users/{userId}` | active |
| 12 | GET | `/api/v2/auth/registrations` | active |
| 13 | POST | `/api/v2/auth/registrations/{userId}/approve` | active |
| 14 | POST | `/api/v2/auth/registrations/{userId}/reject` | active |

## Permission Service

| # | Method | Path | Status |
|---|--------|------|--------|
| 15 | GET | `/api/v2/permission/projects/{projectId}/members` | active |
| 16 | POST | `/api/v2/permission/projects/{projectId}/members` | active |
| 17 | DELETE | `/api/v2/permission/projects/{projectId}/members/{userId}` | active |
| 18 | PUT | `/api/v2/permission/projects/{projectId}/members/{userId}/roles` | active |
| 19 | GET | `/api/v2/permission/projects/{projectId}/context` | active |
| 20 | POST | `/api/v2/permission/projects/{projectId}/baselines` | active |
| 21 | GET | `/api/v2/permission/projects/{projectId}/baselines` | active |
| 22 | POST | `/api/v2/permission/baselines/{baselineId}/lock` | active |
| 23 | POST | `/api/v2/permission/baselines/{baselineId}/unlock` | active |
| 24 | POST | `/api/v2/permission/requirements/{requirementId}/reviews` | active |
| 25 | POST | `/api/v2/permission/reviews/{assignmentId}/approve` | active |
| 26 | POST | `/api/v2/permission/reviews/{assignmentId}/reject` | active |

## Project Service

| # | Method | Path | Status |
|---|--------|------|--------|
| 27 | POST | `/api/v2/manage/projects` | active |
| 28 | GET | `/api/v2/manage/projects` | active |
| 29 | GET | `/api/v2/manage/projects/{projectId}` | active |
| 30 | PATCH | `/api/v2/manage/projects/{projectId}` | active |
| 31 | DELETE | `/api/v2/manage/projects/{projectId}` | active |
| 32 | POST | `/api/v2/manage/projects/{projectId}/milestones` | active |
| 33 | GET | `/api/v2/manage/projects/{projectId}/milestones` | active |
| 34 | POST | `/api/v2/manage/milestones/{milestoneId}/baseline` | active |
| 35 | POST | `/api/v2/manage/projects/{projectId}/branches` | active |
| 36 | GET | `/api/v2/manage/projects/{projectId}/branches` | active |
| 37 | GET | `/api/v2/manage/projects/{projectId}/requirements` | active |
| 38 | POST | `/api/v2/manage/projects/{projectId}/requirements` | active |
| 39 | GET | `/api/v2/manage/projects/{projectId}/defects` | active |
| 40 | POST | `/api/v2/manage/projects/{projectId}/defects` | active |
| 41 | GET | `/api/v2/manage/projects/{projectId}/audits` | active |
| 42 | GET | `/api/v2/manage/projects/{projectId}/traceability/overview` | active |
| 43 | GET | `/api/v2/manage/projects/{projectId}/traceability/coverage` | active |

## Product Service

| # | Method | Path | Status |
|---|--------|------|--------|
| 44 | POST | `/api/v2/product/products` | active |
| 45 | GET | `/api/v2/product/products` | active |
| 46 | GET | `/api/v2/product/products/{productId}` | active |
| 47 | PATCH | `/api/v2/product/products/{productId}` | active |
| 48 | DELETE | `/api/v2/product/products/{productId}` | active |
| 49 | POST | `/api/v2/product/products/{productId}/projects` | active |
| 50 | GET | `/api/v2/product/products/{productId}/projects` | active |
| 51 | GET | `/api/v2/product/products/{productId}/overview` | active |
| 52 | GET | `/api/v2/product/products/{productId}/requirements` | active |
| 53 | GET | `/api/v2/product/products/{productId}/milestones` | active |
| 54 | GET | `/api/v2/product/products/{productId}/baselines` | active |
| 55 | POST | `/api/v2/product/projects/{projectId}/bind` | active |

## Requirement Service

| # | Method | Path | Status |
|---|--------|------|--------|
| 56 | POST | `/api/v2/requirements/projects/{projectId}/requirements` | active |
| 57 | GET | `/api/v2/requirements/projects/{projectId}/requirements` | active |
| 58 | GET | `/api/v2/requirements/{requirementId}` | active |
| 59 | PATCH | `/api/v2/requirements/{requirementId}` | active |
| 60 | DELETE | `/api/v2/requirements/{requirementId}` | active |
| 61 | POST | `/api/v2/requirements/bulk-status` | active |
| 62 | POST | `/api/v2/requirements/{requirementId}/move` | active |
| 63 | POST | `/api/v2/requirements/{requirementId}/baseline` | active |
| 64 | POST | `/api/v2/requirements/projects/{projectId}/test-cases` | active |
| 65 | GET | `/api/v2/requirements/projects/{projectId}/test-cases` | active |
| 66 | POST | `/api/v2/requirements/{requirementId}/bind-testcase` | active |
| 67 | POST | `/api/v2/requirements/projects/{projectId}/defects` | active |
| 68 | GET | `/api/v2/requirements/projects/{projectId}/defects` | active |
| 69 | GET | `/api/v2/requirements/{requirementId}/defects` | active |
| 70 | PATCH | `/api/v2/requirements/defects/{defectId}` | active |
| 71 | DELETE | `/api/v2/requirements/defects/{defectId}` | active |

## Verification

```bash
mvn test -pl services/api-compatibility-tests
mvn test -pl services/gateway-service
```
