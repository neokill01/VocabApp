# VocabApp API 文档

## 基础信息

- Base URL: `http://localhost:3000/api`
- 认证方式: Bearer Token (JWT)
- Content-Type: application/json

## 认证接口

### POST /auth/register

注册新用户

**请求体:**
```json
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "123456"
}
```

**响应:**
```json
{
  "message": "注册成功",
  "user": { "id": 1, "username": "testuser", "email": "test@example.com" },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

### POST /auth/login

用户登录

**请求体:**
```json
{
  "email": "test@example.com",
  "password": "123456"
}
```

**响应:**
```json
{
  "message": "登录成功",
  "user": { "id": 1, "username": "testuser", "email": "test@example.com" },
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

### GET /auth/profile

获取当前用户信息（需要认证）

**请求头:** `Authorization: Bearer <token>`

---

## 单词接口

### GET /words

获取单词列表（需要认证）

**查询参数:**
- `page` - 页码，默认 1
- `limit` - 每页数量，默认 20
- `category` - 分类筛选（如 CET4、CET6）
- `difficulty` - 难度筛选（1-5）
- `search` - 搜索关键词

### GET /words/daily

获取今日待学/待复习单词（需要认证）

**查询参数:**
- `limit` - 数量限制，默认 20
- `type` - 类型：`new`（新词）、`review`（复习）、`all`（全部）

### GET /words/:id

获取单词详情（需要认证）

---

## 学习进度接口

### POST /progress/review

提交复习结果（需要认证）

**请求体:**
```json
{
  "word_id": 1,
  "quality": 4  // 0-5，0=完全不认识，5=非常熟悉
}
```

**响应:**
```json
{
  "message": "复习结果已提交",
  "user_word": {
    "status": "review",
    "ease_factor": 2.6,
    "interval_days": 3,
    "next_review_at": "2024-01-15T00:00:00.000Z",
    "review_count": 2
  }
}
```

### GET /progress/status

获取用户整体进度（需要认证）

**响应:**
```json
{
  "total_words": 100,
  "learned": 30,
  "mastered": 10,
  "learning": 15,
  "review": 5,
  "new": 70,
  "progress": 10
}
```

### GET /progress/today

获取今日学习情况（需要认证）

---

## 统计接口

### GET /stats/summary

学习汇总（需要认证）

**响应:**
```json
{
  "total_words": 100,
  "mastered": 10,
  "mastery_rate": 10,
  "total_reviews": 150,
  "accuracy": 80,
  "study_days": 15,
  "study_hours": 5.5
}
```

### GET /stats/weekly

近 7 天学习趋势（需要认证）

### GET /stats/streak

连续学习天数（需要认证）

**响应:**
```json
{
  "streak": 7,
  "max_streak": 14
}
```
