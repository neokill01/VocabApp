# VocabApp 开发指南

## 1. 环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| Node.js | >= 18 | 服务端运行时 |
| MySQL | >= 8.0 | 数据库 |
| Android Studio | 最新稳定版 | Android 开发 IDE |
| JDK | 17+ | Android 构建需要 |
| Git | 2.x | 版本控制 |

## 2. 快速启动

### 2.1 克隆项目

```bash
git clone git@github.com:neokill01/VocabApp.git
cd VocabApp
```

### 2.2 启动服务端

```bash
cd server

# 安装依赖
yarn install

# 配置环境变量
cp .env.example .env
# 编辑 .env，配置数据库连接和 JWT 密钥

# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS vocabapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 初始化表结构和示例数据
yarn db:init

# 启动开发服务器（热重载）
yarn dev
```

服务默认运行在 `http://localhost:3000`，验证：

```bash
curl http://localhost:3000/api/health
```

### 2.3 运行 Android 客户端

1. 用 Android Studio 打开 `android/` 目录
2. 等待 Gradle Sync 完成
3. 确认 `RetrofitClient.kt` 中 `BASE_URL` 指向服务端地址：
   - 模拟器：`http://10.0.2.2:3000/`
   - 真机：`http://<你的电脑IP>:3000/`
4. 连接设备或启动模拟器，点击 Run

## 3. 项目结构

```
VocabApp/
├── server/                      # 后端服务
│   ├── src/
│   │   ├── index.ts             # 入口：Express 应用、中间件、路由注册
│   │   ├── config/
│   │   │   ├── database.ts      # Sequelize 连接配置
│   │   │   └── initDb.ts        # 数据库初始化脚本（建表 + 种子数据）
│   │   ├── controllers/         # 请求处理（业务逻辑）
│   │   ├── middleware/auth.ts   # JWT 鉴权中间件
│   │   ├── models/              # Sequelize 数据模型
│   │   ├── routes/              # 路由定义（映射 URL → Controller）
│   │   ├── services/            # 业务服务（短信验证码等）
│   │   └── utils/jwt.ts         # JWT 工具函数
│   ├── .env.example             # 环境变量模板
│   ├── .eslintrc.json           # ESLint 配置
│   ├── .prettierrc              # Prettier 配置
│   ├── package.json
│   └── tsconfig.json
│
├── android/                     # Android 客户端
│   ├── app/src/main/java/com/vocabapp/
│   │   ├── data/
│   │   │   ├── api/             # Retrofit 接口定义 + OkHttp 配置
│   │   │   ├── local/           # DataStore Token 管理 + SHA-256 哈希 + TTSManager
│   │   │   ├── model/           # 数据类（请求/响应模型）
│   │   │   └── repository/      # 数据仓库层（封装 API 调用）
│   │   ├── di/AppModule.kt      # Hilt 依赖注入模块
│   │   ├── ui/                  # Compose 页面
│   │   │   ├── auth/            # 登录、注册
│   │   │   ├── home/            # 首页
│   │   │   ├── learn/           # 闪卡学习
│   │   │   ├── quiz/            # 练习模式
│   │   │   ├── stats/           # 学习统计
│   │   │   ├── components/      # 通用组件（FlashCard, SpeakerButton）
│   │   │   ├── navigation/      # 导航图
│   │   │   └── theme/           # Material 3 主题
│   │   └── viewmodel/           # ViewModel 层
│   ├── .editorconfig            # ktlint 配置
│   ├── build.gradle.kts         # 根构建脚本
│   ├── app/build.gradle.kts     # App 模块构建脚本
│   └── gradlew                  # Gradle Wrapper
│
└── docs/                        # 项目文档
```

## 4. 常用命令

### 4.1 服务端

```bash
cd server

yarn dev              # 开发热重载
yarn build            # 编译 TypeScript → dist/
yarn start            # 运行生产构建
yarn db:init          # 初始化数据库（⚠️ 会清空数据）
yarn lint             # ESLint 检查
yarn lint:fix         # ESLint 自动修复
yarn format           # Prettier 格式化
```

### 4.2 Android

```bash
cd android

./gradlew assembleDebug        # 构建 Debug APK
./gradlew installDebug         # 安装到设备
./gradlew test                 # 单元测试
./gradlew connectedAndroidTest # 设备测试
./gradlew lint                 # Android Lint
./gradlew ktlintCheck          # ktlint 代码风格检查
./gradlew ktlintFormat         # ktlint 自动修复
```

## 5. 代码规范

### 5.1 服务端（ESLint + Prettier）

- **缩进**：2 空格
- **引号**：单引号
- **分号**：必须
- **行宽**：100 字符
- **尾逗号**：始终添加
- **未使用变量**：以 `_` 前缀允许忽略
- **`any` 类型**：警告级别，应尽量避免

### 5.2 Android（ktlint）

- **缩进**：4 空格
- **行宽**：120 字符
- **编码**：UTF-8
- **换行符**：LF
- **尾逗号**：必须
- **函数命名**：Compose 函数允许 PascalCase
- **通配符导入**：允许

### 5.3 Git 提交规范

提交信息格式：

```
<类型>: <简短描述>

类型：
- Feat: 新功能
- Fix: 修复 bug
- Style: 代码格式调整
- Refactor: 重构
- Docs: 文档更新
- Chore: 构建/工具变更
```

## 6. 架构约定

### 6.1 服务端分层

```
Route → Controller → Model/Service
```

- **Route**：定义 URL 映射，应用鉴权中间件
- **Controller**：处理请求参数、调用模型、返回响应
- **Model**：Sequelize 数据模型，定义表结构和关联
- **Service**：不属于特定模型的业务逻辑（如短信服务）

### 6.2 Android MVVM

```
View (Compose) → ViewModel → Repository → ApiService
```

- **View**：声明式 UI，观察 ViewModel 的 StateFlow
- **ViewModel**：管理 UI 状态（data class），调用 Repository
- **Repository**：封装 API 调用，返回 `Result<T>`
- **ApiService**：Retrofit 接口定义

### 6.3 状态管理

ViewModel 使用 `MutableStateFlow<UiState>` 模式：

```kotlin
data class XxxUiState(
    val isLoading: Boolean = false,
    val data: SomeType? = null,
    val error: String? = null,
)

@HiltViewModel
class XxxViewModel @Inject constructor(
    private val repository: XxxRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(XxxUiState())
    val uiState: StateFlow<XxxUiState> = _uiState

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.getData()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                data = result.getOrNull(),
                error = result.exceptionOrNull()?.message,
            )
        }
    }
}
```

## 7. 新增功能说明

### 7.1 语音发音功能 (TTS)

**组件说明**：
- `TTSManager`：封装 Android TTS 引擎，提供单词发音能力
- `SpeakerButton`：可复用的发音按钮组件，支持加载状态和错误处理

**使用场景**：
- 首页今日单词列表
- 闪卡学习页面
- 练习模式页面

**实现要点**：
```kotlin
// TTSManager 使用单例模式，通过 Hilt 注入
@Singleton
class TTSManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun speak(text: String) {
        // 使用 Android TextToSpeech API
    }
}

// SpeakerButton 组件
SpeakerButton(
    word = "example",
    modifier = Modifier.size(48.dp)
)
```

### 7.2 冷启动优化

**问题**：APP 冷启动时，即使用户已登录，也会先显示登录页面

**解决方案**：在 `MainActivity.onCreate()` 中检查 Token 状态

```kotlin
// MainActivity.kt
val tokenManager = TokenManager(this)
val isLoggedIn = runBlocking {
    tokenManager.token.first() != null
}
val startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN
```

**实现要点**：
- 使用 DataStore 同步读取 Token（`runBlocking` + `first()`）
- 通过 `remember` 缓存 `startDestination` 避免重组时重复检查
- 已登录状态直接以 HOME 为起始页，`HomeViewModel.init` 自动加载最新数据

## 8. 数据库

### 7.1 初始化

```bash
cd server
yarn db:init
```

此命令会：
1. 同步表结构（`sync({ alter: true })`）
2. 插入 10 个 CET4/CET6 示例单词

### 7.2 表结构变更

开发环境中，服务启动时会自动执行 `sync({ alter: true })` 同步表结构变更。生产环境需手动执行 SQL 迁移。

## 8. 环境变量

服务端 `.env` 文件配置：

| 变量 | 必填 | 默认值 | 说明 |
|------|------|--------|------|
| PORT | 否 | 3000 | 服务端口 |
| DB_HOST | 否 | localhost | MySQL 主机 |
| DB_PORT | 否 | 3306 | MySQL 端口 |
| DB_NAME | 是 | - | 数据库名 |
| DB_USER | 是 | - | 数据库用户 |
| DB_PASSWORD | 是 | - | 数据库密码 |
| JWT_SECRET | 是 | - | JWT 签名密钥（生产环境使用强随机字符串） |
| JWT_EXPIRES_IN | 否 | 7d | Token 有效期 |
| NODE_ENV | 否 | development | 运行环境 |

## 9. 故障排查

### 9.1 数据库连接失败

检查 MySQL 服务是否启动，`.env` 中数据库配置是否正确：

```bash
mysql -u root -p -e "SELECT 1"
```

### 9.2 Android 无法连接服务端

- 模拟器使用 `http://10.0.2.2:3000/`（不是 localhost）
- 真机需确保手机和电脑在同一网络，使用电脑 IP 地址
- 检查电脑防火墙是否放行 3000 端口

### 9.3 Gradle 构建失败

```bash
# 清理缓存重新构建
cd android
./gradlew clean
./gradlew assembleDebug
```

### 9.4 ESLint 报错

```bash
cd server
yarn lint:fix    # 自动修复大部分问题
yarn format      # 格式化代码
```
