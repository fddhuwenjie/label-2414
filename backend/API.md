# 智能社区服务平台 API 文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **认证方式**: Session Cookie

## 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/未登录 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 认证接口 `/api/auth`

### 1. 用户登录

**POST** `/api/auth/login`

**请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```

**成功响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "id": 1,
    "username": "resident",
    "email": "resident@example.com",
    "phone": "13800138001",
    "realName": "张三",
    "role": "RESIDENT",
    "status": 1,
    "createdAt": "2024-01-01T00:00:00"
  }
}
```

**失败响应**:
```json
{
  "code": 400,
  "message": "用户名或密码错误",
  "data": null
}
```

---

### 2. 用户注册

**POST** `/api/auth/register`

**请求体**:
```json
{
  "username": "string (必填, 3-20位)",
  "password": "string (必填, 6-20位)",
  "email": "string (可选)",
  "phone": "string (可选)",
  "realName": "string (可选)",
  "address": "string (可选)",
  "role": "RESIDENT | ADMIN | PROVIDER",
  "companyName": "string (服务商必填)",
  "serviceType": "string (服务商必填)"
}
```

**角色说明**:
- `RESIDENT`: 居民
- `ADMIN`: 物业管理员 (注册后需审核)
- `PROVIDER`: 服务商

**成功响应**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "newuser",
    "role": "RESIDENT",
    "status": 1
  }
}
```

**注意**: 物业管理员注册后 `status` 为 0 (待审核状态)

---

### 3. 用户登出

**POST** `/api/auth/logout`

**成功响应**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

---

### 4. 检查登录状态

**GET** `/api/auth/check`

**成功响应** (已登录):
```json
{
  "code": 200,
  "message": "已登录",
  "data": {
    "id": 1,
    "username": "resident",
    "role": "RESIDENT",
    "status": 1
  }
}
```

**失败响应** (未登录):
```json
{
  "code": 401,
  "message": "未登录",
  "data": null
}
```

---

## 用户接口 `/api/user`

### 1. 获取当前用户信息

**GET** `/api/user/profile`

**需要认证**: 是

**成功响应**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "id": 1,
    "username": "resident",
    "email": "resident@example.com",
    "phone": "13800138001",
    "realName": "张三",
    "address": "XX小区1栋101",
    "role": "RESIDENT",
    "status": 1,
    "createdAt": "2024-01-01T00:00:00",
    "lastLoginAt": "2024-01-15T10:30:00"
  }
}
```

---

## 数据模型

### User 用户

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 用户ID |
| username | String | 用户名 |
| email | String | 邮箱 |
| phone | String | 手机号 |
| realName | String | 真实姓名 |
| address | String | 地址 |
| role | Enum | 角色: RESIDENT/ADMIN/PROVIDER |
| status | Integer | 状态: 0-禁用/待审核, 1-正常 |
| companyName | String | 公司名称 (服务商) |
| serviceType | String | 服务类型 (服务商) |
| createdAt | DateTime | 创建时间 |
| lastLoginAt | DateTime | 最后登录时间 |

---

## 错误处理

所有接口在发生错误时返回统一格式:

```json
{
  "code": 400,
  "message": "错误描述信息",
  "data": null
}
```

### 常见错误

| 错误信息 | 说明 |
|----------|------|
| 用户名和密码不能为空 | 登录时未提供必填字段 |
| 用户名或密码错误 | 登录验证失败 |
| 账号已被禁用，请联系管理员 | 用户状态为禁用 |
| 用户名已存在 | 注册时用户名重复 |
| 邮箱已被注册 | 注册时邮箱重复 |
| 服务商必须填写公司名称 | 服务商注册缺少必填信息 |
