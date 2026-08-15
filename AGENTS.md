# AGENTS.md

## Cursor Cloud specific instructions

本仓库是 Gradle（Kotlin DSL）+ Java 21 + Spring Boot 4.1 的 Monorepo。
环境已预装 Java 21，Gradle Wrapper（`./gradlew`，Gradle 8.14）已提交进仓库，
无需再装 sdkman / nvm / mise。所有命令均在仓库根目录执行。

### 结构
- `packages/common-*` 与 `packages/biz-scope` — 可复用基础库（命名空间 `dev.omni.*`），打成普通 JAR。
- `apps/admin-server` — 可运行的 Spring Boot 后台示例（H2 文件库 + JWT 认证）。端到端联调以它为准。
- `apps/_template` — 新建服务的模板（也会参与编译/测试，本身无需演示）。
- 构建约定在 `buildSrc/src/main/kotlin/*.gradle.kts`；依赖版本在 `gradle/libs.versions.toml`。

### 常用命令（详见 `README.md`）
- 构建：`./gradlew build`
- 测试：`./gradlew test`（或 `./gradlew check` —— 仓库没有单独的静态分析/lint 插件；`check` 只是汇总编译 + 测试）。
- 启动 admin-server：`./gradlew :apps:admin-server:bootRun`

### 非显而易见的注意点
- 新 Pod 上第一次执行 `./gradlew` 会下载 Gradle 发行包和全部依赖（约 1 分钟）；之后缓存在 `~/.gradle`。
- `bootRun` 是前台长驻进程 —— 请放到独立的 tmux session 里启动，不要阻塞当前终端。
- `admin-server` 默认监听 **8080**，且默认激活 `dev` profile（见 `application.yml` 中的 `spring.profiles.active=dev`）。
- `dev` profile 下，`DataInitializer` 会种子化默认管理员 **`admin` / `admin123`** 以及角色/菜单；该初始化是幂等的（可安全重启）。
- 开发库是 H2 **文件**模式，路径 `./data/admin.mv.db`（JDBC：`jdbc:h2:file:./data/admin;MODE=MySQL;AUTO_SERVER=TRUE`，用户 `sa`，密码为空），因此重启后数据仍在。`data/` 与 `uploads/` 运行时创建，且已被 gitignore。
- H2 Web 控制台（仅 dev）：`http://localhost:8080/h2-console`。
- 认证：`POST /api/auth/login` 返回字段是 `data.accessToken`（注意不是 `token`）。请求头带 `Authorization: Bearer <token>`。业务接口（如 `POST /api/system/user/list`、`POST /api/system/user`）无有效 token 时返回 401。CRUD 遵循 `BaseController`：`POST /` 创建，`POST /list`，`POST /page`，`GET/PUT/DELETE /{id}`。
