# Vibe Forum

> 基于 Vibecoding 模式打造的 AI 社区论坛系统，集成 AI 内容审核、热门推荐与高并发点赞等核心能力。

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-6DB33F?logo=springboot&logoColor=white)
![Vue 3](https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vue.js&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Java](https://img.shields.io/badge/Java-8-ED8B00?logo=openjdk&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-blue)

---

## 目录

- [项目简介](#项目简介)
- [核心功能](#核心功能)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [快速开始](#快速开始)
- [环境要求](#环境要求)
- [配置说明](#配置说明)
- [API 文档](#api-文档)
- [压力测试](#压力测试)
- [性能指标](#性能指标)
- [常见问题](#常见问题)

---

## 项目简介

**Vibe Forum** 是一个完整的社区论坛系统，作为 **Vibecoding**（AI 辅助编程）开发模式的实践项目，从 0 到 1 全流程打造，覆盖产品设计、后端开发、前端实现、性能调优和压测验证。

通过 Vibecoding 工作流（需求拆解 → 方案设计 → AI 辅助编码 → 人工 Code Review → 测试验证）高效完成复杂业务系统。

---

## 核心功能

### 用户模块
- 用户注册 / 登录（JWT 无状态认证）
- BCrypt 密码加密
- 个人主页（帖子列表、统计信息、资料编辑）
- 本地 SVG 头像生成（解决国内网络下第三方头像服务被墙问题）

### 帖子模块
- 发布帖子（支持标题、分类、标签、封面图、正文）
- 热门帖子推荐（基于 Hacker News 热度算法 + 时间衰减）
- 最新帖子流
- 按分类浏览（技术 / 生活 / 分享等）
- 帖子详情页（点赞、评论、浏览）

### AI 内容审核
- **双模式审核系统**：本地词库模式（mock）/ OpenAI 远程 API 模式
- **三态决策模型**：`approved`（通过） / `review`（待人工复审） / `rejected`（拒绝）
- 覆盖 9 种风险类别（涉政、暴恐、色情、辱骂、广告等）
- 帖子状态可视化展示

### 互动功能
- 点赞 / 取消点赞（乐观更新 UI）
- 评论与回复
- 收藏（开发中）
- 浏览数自动累加

### 性能优化
- 点赞链路优化：从 4 次 DB 操作降至 3 次
- 悲观锁（PESSIMISTIC_WRITE）解决并发点赞竞态
- 复合索引优化查询
- 定时任务分页化避免 OOM

---

## 技术栈

### 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.18 | 应用框架 |
| Spring Security | 5.7 | 安全认证 |
| Spring Data JPA | 2.7 | ORM 持久化 |
| MySQL | 8.0 | 数据库 |
| JWT (jjwt) | 0.11.5 | 无状态令牌 |
| Lombok | - | 简化 Java 代码 |
| Maven | 3.8+ | 构建工具 |

### 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4 | 渐进式框架（Composition API） |
| Vue Router | 4.3 | 路由管理 |
| Pinia | 2.1 | 状态管理 |
| Element Plus | 2.5 | UI 组件库 |
| Axios | 1.6 | HTTP 客户端 |
| Vite | 5.1 | 构建工具 |
| SCSS | 1.71 | CSS 预处理器 |

---

## 项目结构

```
Chat_System/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/forum/
│   │   ├── common/                   # 通用类（Result、异常、全局处理）
│   │   ├── config/                   # 配置（Security、HotScoreScheduler）
│   │   ├── controller/               # REST 控制器
│   │   │   ├── AuthController.java
│   │   │   ├── PostController.java
│   │   │   ├── UserController.java
│   │   │   └── AvatarController.java
│   │   ├── dto/                      # 数据传输对象
│   │   ├── entity/                   # JPA 实体
│   │   ├── repository/               # 数据访问层
│   │   ├── security/                 # JWT 安全组件
│   │   ├── service/                  # 业务逻辑层
│   │   │   ├── UserService.java
│   │   │   ├── PostService.java
│   │   │   └── AiModerationService.java
│   │   └── utils/                    # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml           # 应用配置
│   │   └── db/                       # 数据库脚本
│   └── pom.xml
├── frontend/                         # Vue 3 前端
│   ├── src/
│   │   ├── api/                      # API 调用层
│   │   ├── components/               # 公共组件
│   │   ├── layout/                   # 布局
│   │   ├── router/                   # 路由配置
│   │   ├── store/                    # Pinia 状态
│   │   ├── styles/                   # 全局样式
│   │   ├── utils/                    # 工具函数
│   │   ├── views/                    # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── vite.config.js
│   └── package.json
├── load_test.js                      # 高并发压力测试脚本
├── test_data.sql                     # 测试数据
├── .gitignore
└── README.md
```

---

## 快速开始

### 1. 准备环境

确保本地已安装：
- JDK 8+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+
- Git

### 2. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本（创建数据库与表结构）
mysql -u root -p < backend/src/main/resources/db/init.sql

# （可选）执行索引优化脚本
mysql -u root -p < backend/src/main/resources/db/migration/add_indexes.sql
```

### 3. 启动后端

```bash
cd backend

# 修改 application.yml 中的数据库密码（默认 root/root）
# 编辑 src/main/resources/application.yml

# 编译并启动
mvn spring-boot:run
```

后端启动后访问：http://localhost:8080/api

### 4. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问：http://localhost:5175

### 5. 体验功能

- 打开浏览器访问 http://localhost:5175
- 注册新账号
- 体验发帖、AI 审核、点赞、热门推荐等功能

---

## 环境要求

| 工具 | 最低版本 | 推荐版本 |
|------|----------|----------|
| JDK | 1.8 | 11+ |
| Maven | 3.6 | 3.9+ |
| MySQL | 5.7 | 8.0+ |
| Node.js | 16 | 18+ LTS |
| npm | 8 | 9+ |

---

## 配置说明

### 后端配置（backend/src/main/resources/application.yml）

```yaml
# 数据库
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/forum_db
    username: root
    password: root  # 改为你的密码

# JWT
jwt:
  secret: YourSecretKey       # 生产环境务必修改
  expiration: 86400000         # 24 小时

# AI 审核
ai:
  moderation:
    enabled: true
    mock: true                 # true=本地词库, false=调用 OpenAI
    api-url: https://api.openai.com/v1/moderations
    api-key: your-key
```

### 前端配置（frontend/vite.config.js）

默认通过 Vite 代理转发 `/api` 请求到 http://localhost:8080，如需修改请编辑 `proxy` 配置。

---

## API 文档

### 认证相关

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /auth/register | 用户注册 | 否 |
| POST | /auth/login | 用户登录 | 否 |
| GET | /auth/me | 获取当前用户 | 是 |
| POST | /auth/logout | 退出登录 | 是 |

### 帖子相关

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /posts/hot | 热门帖子列表 | 否 |
| GET | /posts/list | 最新帖子列表 | 否 |
| GET | /posts/category/{category} | 按分类查询 | 否 |
| GET | /posts/user/{userId} | 用户帖子列表 | 否 |
| GET | /posts/{id} | 帖子详情 | 否 |
| POST | /posts | 发布帖子 | 是 |
| POST | /posts/{id}/like | 点赞/取消点赞 | 是 |

### 用户相关

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /users/{id} | 用户信息 | 否 |
| GET | /users/{id}/stats | 用户统计 | 否 |
| PUT | /users/profile | 更新资料 | 是 |

### 头像服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /avatar/svg?seed=xxx | 生成本地 SVG 头像 |

请求示例：

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dream","password":"123456"}'

# 点赞
curl -X POST http://localhost:8080/api/posts/2/like \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 压力测试

项目内置了 Node.js 压测脚本，模拟高并发点赞场景：

```bash
# 确保后端已启动，然后执行
node load_test.js
```

### 测试场景

| 场景 | 并发 | 预期结果 |
|------|------|----------|
| 20 个不同用户同时点赞 | 20 | 全部成功，likeCount +20 |
| 20 个用户各发 2 次请求 | 40 | 测试同用户并发幂等性 |
| 50 个随机并发请求 | 50 | 测试高并发性能与一致性 |

---

## 性能指标

| 指标 | 数值 | 备注 |
|------|------|------|
| QPS | 215+/s | 50 并发 |
| P50 响应时间 | 131ms | 50 并发 |
| P95 响应时间 | 222ms | 50 并发 |
| P99 响应时间 | 231ms | 50 并发 |
| 并发成功率 | 100% | likeCount 零误差 |
| 点赞 DB 操作 | 3 次 | 优化前 4 次 |

---

## 常见问题

### Q1: AI 审核是真实调用 OpenAI 吗？
默认开启 mock 模式（基于本地关键词词库），可在 application.yml 中设置 `ai.moderation.mock: false` 并配置 `api-key` 切换为真实 OpenAI API 调用。

### Q2: 头像为什么是本地生成的？
原计划使用 Dicebear 服务，但在国内网络环境下经常被墙。改用本地 SVG 生成（基于用户名 hash 选色 + 首字母渲染），零依赖、零网络请求。

### Q3: 并发点赞如何保证数据一致性？
通过 JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` 行级锁 + 复合索引 (post_id, user_id)，确保同一时刻只有一个事务能操作同一条帖子数据。压测 50 并发成功率 100%。

### Q4: 如何重置数据库？
```bash
mysql -u root -p
DROP DATABASE forum_db;
mysql -u root -p < backend/src/main/resources/db/init.sql
```

### Q5: 前端端口不是 5173？
Vite 会自动选择可用端口（5173 → 5174 → 5175...），启动时控制台会显示实际地址。

---

## 开发亮点

### Vibecoding 实践
- 需求拆解 → 方案设计 → AI 辅助编码 → 人工 Code Review → 测试验证
- 完整的工作流展示 AI 辅助编程在复杂业务系统中的落地路径

### 性能优化清单
- 点赞链路 DB 操作 4 → 3 次
- 复合索引优化查询性能
- 悲观锁解决并发竞态
- 定时任务分页化避免 OOM

### 工程质量
- 全局异常处理（GlobalExceptionHandler）
- 统一响应格式（Result<T>）
- JWT 无状态认证 + Spring Security
- BCrypt 密码加密
- 软删除与状态管理

---

## 许可证

MIT License

---

## 致谢

本项目作为 Vibecoding 开发模式的实践作品，展示了 AI 辅助编程在现代全栈开发中的高效应用。

> 享受编码，享受 Vibe
