# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

VocabApp is a full-stack vocabulary learning application with an Android client and Node.js backend. It supports flashcard learning, quiz modes (meaning selection / spelling fill-in), SM-2 spaced repetition scheduling, and learning statistics.

## Commands

### Server (Node.js + TypeScript + Express)

```bash
cd server
yarn install
cp .env.example .env        # configure DB + JWT
yarn db:init                 # sync schema + seed sample words
yarn dev                     # ts-node-dev hot-reload dev server (port 3000)
yarn build                   # tsc → dist/
yarn start                   # node dist/index.js (production)
yarn lint                    # ESLint check
yarn lint:fix                # ESLint auto-fix
yarn format                  # Prettier format all src/**/*.ts
```

### Android (Kotlin + Jetpack Compose)

```bash
cd android
./gradlew assembleDebug           # build debug APK
./gradlew installDebug            # build + install on emulator/device
./gradlew test                    # unit tests
./gradlew connectedAndroidTest    # instrumented tests
./gradlew lint                    # Android lint
./gradlew ktlintCheck             # ktlint style check
./gradlew ktlintFormat            # ktlint auto-fix
```

Run from Android Studio or command line.

## Architecture

### Server — Express MVC + Sequelize ORM

```
server/src/
  index.ts              # entry: Express app, middleware (cors/json), Sequelize sync
  config/database.ts    # Sequelize connection from env vars (MySQL)
  config/initDb.ts      # schema sync + word seeding script
  models/               # Sequelize class models (User, Word, UserWord, StudyRecord, VerificationCode)
  controllers/          # async (req, res) handlers, per-function try/catch
  routes/               # thin Router() + controller wiring, auth middleware per-route
  middleware/auth.ts     # JWT Bearer token verification, extends Request → AuthRequest
  services/smsService   # verification code generation/validation (dev: console.log)
  utils/jwt.ts          # generateToken / verifyToken helpers
```

Key conventions:
- Models use Sequelize class syntax with TypeScript generics (`Attributes` / `CreationAttributes`). Associations are defined at the bottom of each model file.
- Controllers export individual async functions. Error responses use `{ error: string }`.
- Non-production: `sequelize.sync({ alter: true })` runs on startup — auto-migrates schema.

### Android — MVVM + Hilt + Jetpack Compose

```
com.vocabapp/
  data/
    api/              # RetrofitClient (BASE_URL hardcoded), ApiService (suspend functions)
    local/            # TokenManager (DataStore), PasswordHasher (SHA-256)
    model/            # ApiModels.kt — all request/response data classes, @SerializedName
    repository/       # AuthRepository, WordRepository, StatsRepository — return Result<T>
  di/AppModule.kt     # Hilt @Module, provides TokenManager, RetrofitClient, repositories
  ui/                 # Compose screens + NavGraph
  viewmodel/          # @HiltViewModel, StateFlow-based UI state, viewModelScope.launch
  VocabApp.kt         # @HiltAndroidApp Application
  MainActivity.kt     # Single Activity entry point
```

Key conventions:
- ViewModels use `MutableStateFlow<UiState>` pattern with data class state.
- All API calls are `suspend fun` returning `Response<T>` via Retrofit.
- Navigation: string route constants in `Routes` object, lambda callbacks passed to screens.
- Emulator BASE_URL is `http://10.0.2.2:3000/` (Android emulator loopback). Real devices need actual IP.

## Important Patterns

**Dual password hashing**: Client applies SHA-256 before sending; server applies bcrypt on top → `bcrypt(sha256(plaintext))`.

**SM-2 spaced repetition**: Implemented in `progressController.ts`. Word status flows `new → learning → review → mastered` (mastered when interval >= 30 days). Quality rating 0-5 drives recalculation.

**Auth**: JWT-based. Supports email+password and phone+SMS verification code login. SMS is dev-mode only (prints to console).

**Database**: MySQL (not SQLite/Postgres). Sequelize connection pool: max 10, min 0.

## Configuration

Server env vars (see `server/.env.example`): `PORT`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRES_IN`.

Android: `compileSdk=34`, `minSdk=24`, Java 1.8, Compose compiler 1.5.8, Kotlin 1.9.22. Key deps: Hilt 2.50, Retrofit 2.9.0, Room 2.6.1, Navigation Compose 2.7.6.

## Code Quality

- **Server**: ESLint + Prettier. Config: `server/.eslintrc.json`, `server/.prettierrc`. Run `yarn lint` / `yarn format`.
- **Android**: ktlint via `org.jlleitschuh.gradle.ktlint` plugin. Config: `android/.editorconfig`. Run `./gradlew ktlintCheck` / `./gradlew ktlintFormat`.

## Notes

- Code comments are in Chinese throughout.
- No CI/CD configured.
- `server/.env` and `server/node_modules/` are gitignored; `server/yarn.lock` is tracked.
- `android/.idea/` and `android/local.properties/` are gitignored.
