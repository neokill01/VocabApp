# VocabApp

背单词 App — Android 客户端 + Node.js 服务端全栈项目。

支持闪卡学习、选词义/拼写练习、学习统计与进度追踪，基于遗忘曲线的智能复习调度。

## 技术栈

### 服务端 (server/)

| 层 | 技术 |
|---|---|
| 运行时 | Node.js + TypeScript |
| 框架 | Express |
| 数据库 | MySQL + Sequelize ORM |
| 认证 | JWT + bcrypt |

### Android 客户端 (android/)

| 层 | 技术 |
|---|---|
| 语言 | Kotlin |
| UI | Jetpack Compose + Material 3 |
| 依赖注入 | Hilt |
| 网络 | Retrofit + OkHttp |
| 导航 | Navigation Compose |
| 本地存储 | DataStore |
| 语音合成 | Android TTS (Text-to-Speech) |

## 项目结构

```
VocabApp/
├── server/                  # 后端服务
│   └── src/
│       ├── config/          # 数据库配置、初始化脚本
│       ├── controllers/     # 控制器（auth / words / progress / stats）
│       ├── middleware/      # JWT 鉴权中间件
│       ├── models/          # Sequelize 数据模型
│       ├── routes/          # 路由定义
│       ├── services/        # 业务逻辑
│       └── utils/           # 工具函数
├── android/                 # Android 客户端
│   └── app/src/main/java/com/vocabapp/
│       ├── data/            # API / 本地存储 / Repository
│       ├── di/              # Hilt 模块
│       ├── ui/              # Compose 页面（登录 / 首页 / 学习 / 练习 / 统计）
│       └── viewmodel/       # ViewModel 层
└── docs/
    ├── project-overview.md  # 项目总览
    ├── user-guide.md        # 用户使用指南
    ├── dev-guide.md         # 开发指南
    ├── api.md               # API 接口文档
    └── server-deployment.md # 服务端部署文档
```

## 功能特性

- **用户认证** — 注册/登录（邮箱密码 + 手机号验证码），JWT 鉴权，客户端密码 SHA-256 前置哈希
- **冷启动优化** — 已登录状态直接进入首页，无需重复登录
- **单词浏览** — 分页列表，按分类/难度筛选，关键词搜索
- **闪卡学习** — 翻转卡片记忆单词，支持标记「认识/不认识」
- **练习模式** — 选词义、拼写填空两种题型
- **语音发音** — 基于 Android TTS 引擎，支持单词发音（首页/闪卡/练习三页面）
- **智能复习** — 基于 SM-2 遗忘曲线算法调度复习计划
- **学习统计** — 连续天数、掌握率饼图、7 天趋势图、汇总数据

## 快速开始

### 前置条件

- Node.js >= 18
- MySQL >= 8.0
- Android Studio (Android SDK 34)

### 启动服务端

```bash
cd server

# 安装依赖
yarn install

# 配置环境变量
cp .env.example .env
# 编辑 .env 填入数据库连接信息和 JWT 密钥

# 初始化数据库（创建表结构）
yarn db:init

# 启动开发服务器
yarn dev
```

服务默认运行在 `http://localhost:3000`。

### 运行 Android 客户端

1. 用 Android Studio 打开 `android/` 目录
2. 在 `RetrofitClient.kt` 中确认 `BASE_URL` 指向服务端地址
3. 连接设备或启动模拟器，点击 Run

## 环境变量

服务端需要以下环境变量（见 `server/.env.example`）：

| 变量 | 说明 | 示例 |
|---|---|---|
| `PORT` | 服务端口 | `3000` |
| `DB_HOST` | MySQL 主机 | `localhost` |
| `DB_PORT` | MySQL 端口 | `3306` |
| `DB_NAME` | 数据库名 | `vocabapp` |
| `DB_USER` | 数据库用户 | `root` |
| `DB_PASSWORD` | 数据库密码 | — |
| `JWT_SECRET` | JWT 签名密钥 | — |
| `JWT_EXPIRES_IN` | Token 有效期 | `7d` |

## 代码质量

### 服务端 — ESLint + Prettier

```bash
cd server
yarn lint          # 检查代码规范
yarn lint:fix      # 自动修复
yarn format        # Prettier 格式化
```

配置文件：`server/.eslintrc.json`、`server/.prettierrc`

### Android — ktlint

```bash
cd android
./gradlew ktlintCheck      # 检查代码规范
./gradlew ktlintFormat     # 自动修复
```

配置文件：`android/.editorconfig`

## 文档

| 文档 | 说明 |
|------|------|
| [项目总览](docs/project-overview.md) | 功能范围、技术架构、安全设计 |
| [用户使用指南](docs/user-guide.md) | 注册登录、闪卡学习、练习模式、学习统计 |
| [开发指南](docs/dev-guide.md) | 环境搭建、项目结构、代码规范、架构约定 |
| [API 接口文档](docs/api.md) | 认证、单词、学习进度、统计四大模块接口 |
| [服务端部署](docs/server-deployment.md) | 环境配置、数据库设计、PM2/Nginx/Docker 部署 |
