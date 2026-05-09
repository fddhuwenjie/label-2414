# 智能社区服务平台 (Smart Community Service Platform)

## How to Run

### Docker 启动（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd smart-community-platform

# 使用 Docker Compose 启动所有服务
docker compose up --build -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f

# 停止服务
docker compose down
```

启动后访问：
- 前端：http://localhost:8081
- 后端 API：http://localhost:8080/api
- MySQL：localhost:3414

### 本地启动

#### 1. 数据库配置
```bash
# 确保 MySQL 8.0+ 已安装并运行
# 创建数据库
mysql -u root -p < backend/src/main/resources/sql/init.sql
```

#### 2. 后端启动
```bash
cd backend
# 修改 src/main/resources/db.properties 中的数据库连接信息
mvn clean package
# 将生成的 target/smart-community.war 部署到 Tomcat 9+ 的 webapps 目录
# 启动 Tomcat
$CATALINA_HOME/bin/startup.sh
```

#### 3. 前端启动
```bash
cd frontend
npm install
npm run dev
```

本地访问：
- 前端：http://localhost:5173
- 后端 API：http://localhost:8080/api

## Services

| 服务 | 端口 | 描述 |
|------|------|------|
| frontend | 8081 (Docker) / 5173 (本地) | Vue3 前端应用 |
| backend | 8080 | Java Servlet 后端 API |
| mysql | 3414 | MySQL 8.0 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 | 描述 |
|------|--------|------|------|
| 居民 | resident | 123456 | 普通居民账号 |
| 物业管理员 | admin | 123456 | 物业管理员账号 |
| 服务商 | provider | 123456 | 服务商账号 |

## 题目内容

使用Java设计智能社区服务平台（Smart Community Service Platform），先做一个严谨详细的注册登录功能（多角色注册登录：居民、物业管理员、服务商三种角色） 
技术栈要求： 
• 	 后端：Servlet、Filter、Listener、JDBC 
• 	 前端：HTML5、CSS3、JavaScript（可选Vue3等前端框架） 
• 	 数据库：MySQL 8.0+ 
• 	 服务器：Tomcat 9+ 
• 	 构建工具：Maven 
• 	 团队协作工具：git 
•   数据库工具：navicat

### 项目名称
智能社区服务平台（Smart Community Service Platform）

### 功能要求
多角色注册登录功能：
- 居民（Resident）：社区居民，可以使用社区服务
- 物业管理员（Admin）：管理社区事务
- 服务商（Provider）：提供各类社区服务

### 技术栈
- **后端**：Servlet、Filter、Listener、JDBC
- **前端**：HTML5、CSS3、JavaScript、Vue3
- **数据库**：MySQL 8.0+
- **服务器**：Tomcat 9+
- **构建工具**：Maven
- **容器化**：Docker、Docker Compose

---

## 项目介绍

智能社区服务平台是一个基于 Java Servlet 和 Vue3 的全栈 Web 应用，旨在为社区居民、物业管理员和服务商提供统一的服务平台。

### 核心功能

#### 用户认证模块
- 多角色注册（居民、物业管理员、服务商）
- 安全登录（密码加密存储）
- 会话管理（Session + Cookie）
- 登录状态保持
- 权限验证

### 技术特点

1. **后端架构**
   - 基于 Servlet 的 MVC 架构
   - Filter 实现统一的请求过滤和权限验证
   - Listener 监听应用生命周期和会话管理
   - HikariCP 数据库连接池管理
   - 密码使用 SHA-256 加密存储
   - 支持环境变量配置（适用于容器化部署）

2. **前端架构**
   - Vue3 Composition API
   - Vue Router 路由管理
   - Pinia 状态管理
   - Axios HTTP 客户端
   - 响应式设计

3. **安全特性**
   - 密码加密存储
   - CORS 跨域配置
   - Session 会话管理
   - 登录状态验证
   - 物业管理员注册审核机制

### API 文档

详细的 API 接口文档请参考 [backend/API.md](backend/API.md)

### 环境变量配置

生产环境建议使用环境变量覆盖默认配置：

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| DB_HOST | 数据库主机 | localhost |
| DB_PORT | 数据库端口 | 3306 |
| DB_NAME | 数据库名称 | smart_community |
| DB_USER | 数据库用户名 | root |
| DB_PASSWORD | 数据库密码 | root123456 |

### 项目结构

```
smart-community-platform/
├── backend/                    # 后端项目
│   ├── src/main/java/         # Java 源码
│   ├── src/main/resources/    # 配置文件和 SQL
│   ├── src/main/webapp/       # Web 资源
│   ├── Dockerfile             # 后端 Docker 配置
│   └── pom.xml                # Maven 配置
├── frontend/                   # 前端项目
│   ├── src/                   # Vue3 源码
│   ├── Dockerfile             # 前端 Docker 配置
│   └── package.json           # npm 配置
├── docker compose.yml         # Docker Compose 配置
├── .gitignore                 # Git 忽略文件
└── README.md                  # 项目说明
```
