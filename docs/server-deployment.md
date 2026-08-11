# VocabApp 服务端部署文档

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [项目结构](#3-项目结构)
4. [环境要求](#4-环境要求)
5. [环境变量配置](#5-环境变量配置)
6. [安装与启动](#6-安装与启动)
7. [数据库设计](#7-数据库设计)
8. [API 接口文档](#8-api-接口文档)
9. [认证机制](#9-认证机制)
10. [核心业务逻辑](#10-核心业务逻辑)
11. [生产环境部署](#11-生产环境部署)
12. [已知问题](#12-已知问题)

---

## 1. 项目概述

VocabApp 服务端是一个基于 Node.js 的 RESTful API 服务，为英语单词学习应用提供后端支持。主要功能包括：

- 用户注册与登录认证
- 单词库管理（分页、筛选、搜索）
- 基于 SM-2 算法的间隔重复学习系统
- 学习进度跟踪与统计分析

---

## 2. 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 运行时 | Node.js | v23.11.0 |
| 语言 | TypeScript | ^5.3.2 |
| Web 框架 | Express | ^4.18.2 |
| ORM | Sequelize | ^6.35.2 |
| 数据库 | MySQL | - |
| 认证 | JWT (jsonwebtoken) | ^9.0.2 |
| 密码加密 | bcrypt | ^5.1.1 |

---

## 3. 项目结构

```
server/
├── .env                        # 环境变量配置
├── .env.example                # 环境变量模板
├── package.json                # 项目配置与依赖
├── tsconfig.json               # TypeScript 编译配置
├── yarn.lock                   # 依赖锁定文件
└── src/
    ├── index.ts                # 应用入口
    ├── config/
    │   ├── database.ts         # 数据库连接配置
    │   └── initDb.ts           # 数据库初始化脚本
    ├── controllers/
    │   ├── authController.ts   # 认证控制器
    │   ├── wordController.ts   # 单词控制器
    │   ├── progressController.ts # 学习进度控制器
    │   └── statsController.ts  # 统计控制器
    ├── middleware/
    │   └── auth.ts             # JWT 认证中间件
    ├── models/
    │   ├── index.ts            # 模型统一导出
    │   ├── User.ts             # 用户模型
    │   ├── Word.ts             # 单词模型
    │   ├── UserWord.ts         # 用户-单词关联模型
    │   └── StudyRecord.ts     # 学习记录模型
    ├── routes/
    │   ├── auth.ts             # 认证路由
    │   ├── words.ts            # 单词路由
    │   ├── progress.ts         # 学习进度路由
    │   └── stats.ts            # 统计路由
    └── utils/
        └── jwt.ts              # JWT 工具函数
```

---

## 4. 环境要求

- **Node.js**: >= 18.x（推荐 20.x 或更高）
- **MySQL**: >= 5.7 或 MariaDB >= 10.3
- **yarn**: >= 1.22.x（或 npm >= 9.x）

---

## 5. 环境变量配置

创建 `.env` 文件（参考 `.env.example`）：

```bash
# 服务器配置
PORT=3000

# MySQL 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=vocabapp
DB_USER=root
DB_PASSWORD=your_password

# JWT 配置
JWT_SECRET=your_jwt_secret_key_here    # 生产环境请使用强随机字符串
JWT_EXPIRES_IN=7d                      # Token 过期时间
```

### 环境变量说明

| 变量名 | 必填 | 默认值 | 说明 |
|--------|------|--------|------|
| `PORT` | 否 | 3000 | 服务器监听端口 |
| `DB_HOST` | 否 | localhost | MySQL 主机地址 |
| `DB_PORT` | 否 | 3306 | MySQL 端口 |
| `DB_NAME` | 是 | - | 数据库名称 |
| `DB_USER` | 是 | - | 数据库用户名 |
| `DB_PASSWORD` | 是 | - | 数据库密码 |
| `JWT_SECRET` | 是 | - | JWT 签名密钥 |
| `JWT_EXPIRES_IN` | 否 | 7d | JWT 过期时间 |
| `NODE_ENV` | 否 | development | 运行环境（development/production） |

### 隐式配置

- **数据库连接池**: max=10, min=0, acquire=30000ms, idle=10000ms
- **Sequelize 日志**: `NODE_ENV=development` 时开启 SQL 日志
- **表结构同步**: 非 production 环境自动 `sync({ alter: true })`

---

## 6. 安装与启动

### 6.1 安装依赖

```bash
cd server

# 使用 yarn（推荐）
yarn install

# 或使用 npm
npm install
```

> **注意**: 如果遇到 SSL 证书问题，可使用 `NODE_TLS_REJECT_UNAUTHORIZED=0 yarn install`

### 6.2 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 文件，填入实际配置
```

### 6.3 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS vocabapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 初始化表结构和示例数据（会删除已有数据！）
yarn db:init
```

### 6.4 启动服务

```bash
# 开发模式（热重载）
yarn dev

# 生产模式
yarn build
yarn start
```

### 6.5 验证服务

```bash
curl http://localhost:3000/api/health
# 预期返回: {"status":"ok","timestamp":"..."}
```

---

## 7. 数据库设计

### 7.1 ER 图

```
┌─────────────┐       ┌──────────────┐       ┌─────────────┐
│    users     │       │  user_words   │       │    words     │
├─────────────┤       ├──────────────┤       ├─────────────┤
│ id (PK)     │──┐    │ id (PK)      │    ┌──│ id (PK)     │
│ username    │  └───>│ user_id (FK) │    │  │ word        │
│ email       │       │ word_id (FK) │<───┘  │ phonetic    │
│ password_hash│      │ status       │       │ meaning_cn  │
│ created_at  │       │ ease_factor  │       │ example_en  │
└─────────────┘       │ interval_days│       │ example_cn  │
       │              │ next_review_at│      │ difficulty  │
       │              │ review_count │       │ category    │
       │              │ correct_count│       └─────────────┘
       │              │ last_reviewed_at│
       │              └──────────────┘
       │
       │              ┌──────────────┐
       │              │study_records │
       └─────────────>│              │
                      │ id (PK)      │
                      │ user_id (FK) │
                      │ study_date   │
                      │ new_words    │
                      │ reviewed_words│
                      │ correct_rate │
                      │ study_seconds│
                      └──────────────┘
```

### 7.2 users 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INTEGER | PK, 自增 | 用户 ID |
| username | STRING(50) | NOT NULL, UNIQUE | 用户名（2-50 字符） |
| email | STRING(100) | NOT NULL, UNIQUE | 邮箱 |
| password_hash | STRING(255) | NOT NULL | 密码哈希（bcrypt） |
| created_at | DATETIME | 自动 | 注册时间 |

**特性**: 密码在创建时自动通过 bcrypt 加密（salt rounds=10），`toJSON()` 时隐藏 `password_hash`。

### 7.3 words 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INTEGER | PK, 自增 | 单词 ID |
| word | STRING(100) | NOT NULL | 英文单词 |
| phonetic | STRING(100) | 可空 | 音标 |
| meaning_cn | TEXT | NOT NULL | 中文释义 |
| example_en | TEXT | 可空 | 英文例句 |
| example_cn | TEXT | 可空 | 中文例句翻译 |
| difficulty | TINYINT | 默认 1 | 难度等级（1-5） |
| category | STRING(50) | 可空 | 分类（如 CET4、CET6） |

### 7.4 user_words 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INTEGER | PK, 自增 | 记录 ID |
| user_id | INTEGER | FK -> users.id | 用户 ID |
| word_id | INTEGER | FK -> words.id | 单词 ID |
| status | ENUM | new/learning/review/mastered | 学习状态 |
| ease_factor | FLOAT | 默认 2.5 | SM-2 难度因子 |
| interval_days | INTEGER | 默认 0 | 复习间隔（天） |
| next_review_at | DATETIME | 可空 | 下次复习时间 |
| review_count | INTEGER | 默认 0 | 总复习次数 |
| correct_count | INTEGER | 默认 0 | 正确次数 |
| last_reviewed_at | DATETIME | 可空 | 最后复习时间 |

**约束**: `(user_id, word_id)` 唯一索引

### 7.5 study_records 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INTEGER | PK, 自增 | 记录 ID |
| user_id | INTEGER | FK -> users.id | 用户 ID |
| study_date | DATEONLY | NOT NULL | 学习日期 |
| new_words | INTEGER | 默认 0 | 当日新学单词数 |
| reviewed_words | INTEGER | 默认 0 | 当日复习单词数 |
| correct_rate | FLOAT | 可空 | 当日正确率 |
| study_seconds | INTEGER | 默认 0 | 当日学习时长（秒） |

**约束**: `(user_id, study_date)` 唯一索引

---

## 8. API 接口文档

**基础路径**: `http://localhost:3000`

### 8.1 系统接口

#### 健康检查

```
GET /api/health
```

**响应**:
```json
{
  "status": "ok",
  "timestamp": "2024-01-01T00:00:00.000Z"
}
```

---

### 8.2 认证模块 `/api/auth`

#### 用户注册

```
POST /api/auth/register
```

**请求体**:
```json
{
  "username": "string",    // 2-50 字符
  "email": "string",       // 邮箱格式
  "password": "string"     // 至少 6 位
}
```

**响应** (201):
```json
{
  "message": "注册成功",
  "user": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "created_at": "2024-01-01T00:00:00.000Z"
  },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

#### 用户登录

```
POST /api/auth/login
```

**请求体**:
```json
{
  "email": "string",
  "password": "string"
}
```

**响应** (200):
```json
{
  "message": "登录成功",
  "user": { ... },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

#### 获取用户信息

```
GET /api/auth/profile
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "user": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "created_at": "2024-01-01T00:00:00.000Z"
  }
}
```

---

### 8.3 单词模块 `/api/words`

> 所有接口需要认证

#### 获取单词列表

```
GET /api/words?page=1&limit=20&category=CET4&difficulty=1&search=hello
Authorization: Bearer <token>
```

**查询参数**:
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| page | number | 1 | 页码 |
| limit | number | 20 | 每页数量 |
| category | string | - | 分类筛选 |
| difficulty | number | - | 难度筛选（1-5） |
| search | string | - | 搜索关键词 |

**响应** (200):
```json
{
  "words": [
    {
      "id": 1,
      "word": "hello",
      "phonetic": "/həˈloʊ/",
      "meaning_cn": "你好",
      "example_en": "Hello, how are you?",
      "example_cn": "你好，你怎么样？",
      "difficulty": 1,
      "category": "CET4"
    }
  ],
  "pagination": {
    "total": 100,
    "page": 1,
    "limit": 20,
    "totalPages": 5
  }
}
```

#### 获取今日单词

```
GET /api/words/daily?limit=20&type=all
Authorization: Bearer <token>
```

**查询参数**:
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| limit | number | 20 | 数量限制 |
| type | string | all | 类型：new/review/all |

**响应** (200):
```json
{
  "words": [ ... ],
  "total": 15
}
```

#### 获取单词详情

```
GET /api/words/:id
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "word": {
    "id": 1,
    "word": "hello",
    "phonetic": "/həˈloʊ/",
    "meaning_cn": "你好",
    "example_en": "Hello, how are you?",
    "example_cn": "你好，你怎么样？",
    "difficulty": 1,
    "category": "CET4"
  }
}
```

---

### 8.4 学习进度模块 `/api/progress`

> 所有接口需要认证

#### 提交复习结果

```
POST /api/progress/review
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "word_id": 1,
  "quality": 4    // 0-5，0-2 为错误，3-5 为正确
}
```

**quality 评分标准**:
| 值 | 含义 |
|----|------|
| 0 | 完全不记得 |
| 1 | 错误，但看到答案后记起 |
| 2 | 错误，但答案很熟悉 |
| 3 | 正确，但很费力 |
| 4 | 正确，略有犹豫 |
| 5 | 完美回答 |

**响应** (200):
```json
{
  "message": "复习记录已更新",
  "user_word": {
    "status": "learning",
    "ease_factor": 2.5,
    "interval_days": 1,
    "next_review_at": "2024-01-02T00:00:00.000Z",
    "review_count": 1
  }
}
```

#### 获取学习进度

```
GET /api/progress/status
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "total_words": 1000,
  "learned": 150,
  "mastered": 50,
  "learning": 80,
  "review": 20,
  "new": 850,
  "progress": 15.0
}
```

#### 获取今日学习情况

```
GET /api/progress/today
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "today": {
    "new_words": 10,
    "reviewed_words": 20,
    "correct_rate": 0.85,
    "study_seconds": 1800
  },
  "pending_review": 5
}
```

---

### 8.5 统计模块 `/api/stats`

> 所有接口需要认证

#### 学习汇总

```
GET /api/stats/summary
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "total_words": 1000,
  "mastered": 50,
  "mastery_rate": 5.0,
  "total_reviews": 500,
  "accuracy": 82.5,
  "study_days": 30,
  "study_hours": 25.5
}
```

#### 周趋势

```
GET /api/stats/weekly
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "weekly": [
    {
      "date": "2024-01-01",
      "new_words": 10,
      "reviewed_words": 20,
      "correct_rate": 0.85,
      "study_seconds": 1800
    }
    // ... 最近 7 天
  ]
}
```

#### 连续学习天数

```
GET /api/stats/streak
Authorization: Bearer <token>
```

**响应** (200):
```json
{
  "streak": 7,
  "max_streak": 30
}
```

---

## 9. 认证机制

### 9.1 JWT Token

- **算法**: HS256
- **Payload**: `{ userId: number }`
- **过期时间**: 由 `JWT_EXPIRES_IN` 配置（默认 7 天）
- **传递方式**: `Authorization: Bearer <token>`

### 9.2 认证流程

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│   客户端     │         │   服务端     │         │   数据库     │
└──────┬──────┘         └──────┬──────┘         └──────┬──────┘
       │                       │                       │
       │  POST /auth/login     │                       │
       │  {email, password}    │                       │
       │──────────────────────>│                       │
       │                       │  查询用户              │
       │                       │──────────────────────>│
       │                       │<──────────────────────│
       │                       │                       │
       │                       │  验证密码 (bcrypt)     │
       │                       │  生成 JWT              │
       │<──────────────────────│                       │
       │  { token, user }      │                       │
       │                       │                       │
       │  GET /api/words       │                       │
       │  Authorization: Bearer│                       │
       │──────────────────────>│                       │
       │                       │  验证 JWT              │
       │                       │  查询用户              │
       │                       │──────────────────────>│
       │<──────────────────────│                       │
       │  { data }             │                       │
```

### 9.3 受保护的路由

| 路由 | 认证要求 |
|------|----------|
| `/api/health` | 无 |
| `/api/auth/register` | 无 |
| `/api/auth/login` | 无 |
| `/api/auth/profile` | 需要认证 |
| `/api/words/*` | 需要认证 |
| `/api/progress/*` | 需要认证 |
| `/api/stats/*` | 需要认证 |

---

## 10. 核心业务逻辑

### 10.1 SM-2 间隔重复算法

系统使用 SM-2 算法计算单词的复习间隔：

```typescript
function calculateNextReview(quality, easeFactor, interval, reviewCount) {
  if (quality < 3) {
    // 答错：重置间隔
    return { interval: 1, easeFactor, status: 'learning' };
  }

  // 答对：计算下次间隔
  let newInterval;
  if (reviewCount === 0) newInterval = 1;
  else if (reviewCount === 1) newInterval = 3;
  else if (reviewCount === 2) newInterval = 7;
  else newInterval = Math.round(interval * easeFactor);

  // 更新难度因子
  const newEaseFactor = Math.max(1.3,
    easeFactor + 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
  );

  // 判断是否掌握
  const status = newInterval >= 30 ? 'mastered' : 'review';

  return { interval: newInterval, easeFactor: newEaseFactor, status };
}
```

### 10.2 学习状态流转

```
new → learning → review → mastered
         ↑          │
         └──────────┘
           (答错时回退)
```

| 状态 | 说明 |
|------|------|
| new | 未学习 |
| learning | 学习中（间隔 < 7 天） |
| review | 复习中（7 天 ≤ 间隔 < 30 天） |
| mastered | 已掌握（间隔 ≥ 30 天） |

---

## 11. 生产环境部署

### 11.1 环境准备

```bash
# 1. 设置 NODE_ENV
export NODE_ENV=production

# 2. 使用强随机字符串作为 JWT_SECRET
export JWT_SECRET=$(openssl rand -base64 32)

# 3. 配置生产数据库
export DB_HOST=your-production-db-host
export DB_PASSWORD=strong-password
```

### 11.2 构建与启动

```bash
# 安装依赖
yarn install --production

# 编译 TypeScript
yarn build

# 启动服务
yarn start
```

### 11.3 使用 PM2 管理进程

```bash
# 安装 PM2
npm install -g pm2

# 启动服务
pm2 start dist/index.js --name vocabapp-server

# 常用命令
pm2 status              # 查看状态
pm2 logs vocabapp-server # 查看日志
pm2 restart vocabapp-server # 重启服务
pm2 stop vocabapp-server    # 停止服务
```

### 11.4 Nginx 反向代理配置

```nginx
server {
    listen 80;
    server_name api.vocabapp.com;

    location / {
        proxy_pass http://localhost:3000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_cache_bypass $http_upgrade;
    }
}
```

### 11.5 Docker 部署（可选）

```dockerfile
FROM node:20-alpine

WORKDIR /app

COPY package*.json ./
RUN npm install --production

COPY dist ./dist
COPY .env ./

EXPOSE 3000

CMD ["node", "dist/index.js"]
```

```bash
# 构建镜像
docker build -t vocabapp-server .

# 运行容器
docker run -d -p 3000:3000 --name vocabapp vocabapp-server
```

### 11.6 数据库初始化（生产环境）

```bash
# 生产环境不使用 sync，需手动创建表
# 可以导出开发环境的表结构
mysqldump -u root -p --no-data vocabapp > schema.sql

# 在生产环境导入
mysql -u root -p vocabapp < schema.sql
```

---

## 12. 已知问题

### 12.1 progressController.ts 中的 bug

**文件**: `src/controllers/progressController.ts`

**问题 1**: 第 196 行 `getStatus` 函数中，引用了未定义的变量 `mastered`，应为 `statusMap.mastered`。

**问题 2**: 第 127-137 行 `correct_rate` 计算逻辑存在运算符优先级问题。

**临时解决方案**: 这些 bug 不影响核心学习功能，但会导致统计接口返回错误数据。

---

## 附录

### A. 依赖包清单

**生产依赖**:
| 包名 | 版本 | 用途 |
|------|------|------|
| express | ^4.18.2 | Web 框架 |
| sequelize | ^6.35.2 | ORM |
| mysql2 | ^3.7.0 | MySQL 驱动 |
| jsonwebtoken | ^9.0.2 | JWT 认证 |
| bcrypt | ^5.1.1 | 密码加密 |
| cors | ^2.8.5 | 跨域支持 |
| dotenv | ^16.3.1 | 环境变量 |

**开发依赖**:
| 包名 | 版本 | 用途 |
|------|------|------|
| typescript | ^5.3.2 | TypeScript 编译器 |
| ts-node | ^10.9.2 | TS 直接运行 |
| ts-node-dev | ^2.0.0 | 开发热重载 |
| @types/* | - | 类型定义 |

### B. NPM 脚本

| 命令 | 说明 |
|------|------|
| `yarn dev` | 开发模式（热重载） |
| `yarn build` | 编译 TypeScript |
| `yarn start` | 生产模式运行 |
| `yarn db:init` | 初始化数据库（危险！会删除数据） |

### C. 错误码参考

| HTTP 状态码 | 说明 |
|-------------|------|
| 200 | 成功 |
| 201 | 创建成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或 Token 无效 |
| 404 | 资源不存在 |
| 409 | 资源冲突（如用户名已存在） |
| 500 | 服务器内部错误 |

---

*文档生成时间: 2026-08-11*
*版本: 1.0.0*
