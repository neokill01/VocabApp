# VocabApp 项目总览

## 1. 项目简介

VocabApp 是一款英语单词学习应用，采用 Android 客户端 + Node.js 服务端的全栈架构。核心目标是帮助用户高效记忆英语单词，基于遗忘曲线理论实现智能复习调度。

## 2. 功能范围

### 2.1 用户系统

| 功能 | 说明 |
|------|------|
| 邮箱注册 | 用户名 + 邮箱 + 密码注册，密码客户端 SHA-256 前置哈希 + 服务端 bcrypt 双重加密 |
| 邮箱登录 | 邮箱 + 密码登录，返回 JWT Token |
| 手机号登录 | 手机号 + 6 位短信验证码登录，未注册用户自动创建账号 |
| Token 鉴权 | JWT Token 有效期 7 天，过期需重新登录 |

### 2.2 单词学习

| 功能 | 说明 |
|------|------|
| 闪卡学习 | 翻转卡片展示单词释义，支持标记「认识/不认识」 |
| 选词义练习 | 4 选 1 选择正确中文释义 |
| 拼写填空 | 根据中文释义拼写英文单词 |
| 每日推荐 | 自动推荐今日待学新词 + 待复习单词 |
| 语音发音 | 基于 Android TTS 引擎，支持单词发音，覆盖首页/闪卡/练习三页面 |

### 2.3 智能复习

| 功能 | 说明 |
|------|------|
| SM-2 算法 | 基于 SuperMemo 2 间隔重复算法，根据用户反馈动态调整复习间隔 |
| 状态流转 | new → learning → review → mastered，答错自动回退 |
| 复习提醒 | 自动计算下次复习时间，到期单词优先展示 |

### 2.4 学习统计

| 功能 | 说明 |
|------|------|
| 连续天数 | 当前连续学习天数 + 历史最长连续天数 |
| 学习汇总 | 总单词数、已掌握数、掌握率、总复习次数、正确率、学习时长 |
| 掌握率饼图 | 已掌握 / 学习中 / 待复习 / 未学习的分布 |
| 周趋势图 | 近 7 天每日新学单词数、复习单词数变化趋势 |

## 3. 技术架构

### 3.1 整体架构

```
┌─────────────────────┐     HTTP/JSON     ┌─────────────────────┐
│   Android 客户端     │ ◄──────────────► │   Node.js 服务端     │
│                     │                   │                     │
│  Kotlin + Compose   │                   │  Express + Sequelize │
│  MVVM + Hilt        │                   │  MVC + JWT          │
└─────────────────────┘                   └──────────┬──────────┘
                                                     │
                                          ┌──────────▼──────────┐
                                          │      MySQL 数据库    │
                                          │                     │
                                          │  users / words      │
                                          │  user_words         │
                                          │  study_records      │
                                          │  verification_codes │
                                          └─────────────────────┘
```

### 3.2 客户端技术栈

| 层 | 技术 | 说明 |
|---|---|---|
| UI | Jetpack Compose + Material 3 | 声明式 UI 框架 |
| 架构 | MVVM | ViewModel + StateFlow 管理 UI 状态 |
| 依赖注入 | Hilt | Google 官方 DI 框架 |
| 网络 | Retrofit + OkHttp | HTTP 客户端，支持拦截器自动注入 Token |
| 导航 | Navigation Compose | 页面路由管理 |
| 本地存储 | DataStore | Token 持久化 |

### 3.3 服务端技术栈

| 层 | 技术 | 说明 |
|---|---|---|
| 运行时 | Node.js + TypeScript | 类型安全的 JavaScript 运行时 |
| 框架 | Express | 轻量 Web 框架 |
| ORM | Sequelize | MySQL 对象关系映射 |
| 认证 | JWT + bcrypt | Token 鉴权 + 密码加密 |

## 4. 数据模型

### 4.1 核心实体关系

```
users ──1:N──► user_words ◄──N:1── words
   │
   └──1:N──► study_records
```

### 4.2 用户单词状态

| 状态 | 含义 | 复习间隔 |
|------|------|----------|
| new | 未学习 | — |
| learning | 学习中 | 1-7 天 |
| review | 复习中 | 7-30 天 |
| mastered | 已掌握 | ≥ 30 天 |

## 5. 安全设计

| 措施 | 说明 |
|------|------|
| 密码双重哈希 | 客户端 SHA-256 → 服务端 bcrypt(salt=10) |
| JWT 鉴权 | HS256 签名，7 天有效期 |
| 请求拦截 | OkHttp 拦截器自动附加 Authorization 头 |
| 环境变量隔离 | 敏感配置通过 .env 文件管理，不入代码库 |

## 6. 代码质量

| 工具 | 范围 | 配置文件 |
|------|------|----------|
| ESLint + Prettier | 服务端 TypeScript | `server/.eslintrc.json`, `server/.prettierrc` |
| ktlint | Android Kotlin | `android/.editorconfig` |

## 7. 文档索引

| 文档 | 内容 |
|------|------|
| [project-overview.md](project-overview.md) | 项目总览（本文档） |
| [user-guide.md](user-guide.md) | 用户使用指南 |
| [dev-guide.md](dev-guide.md) | 开发指南 |
| [api.md](api.md) | API 接口文档 |
| [server-deployment.md](server-deployment.md) | 服务端部署文档 |
