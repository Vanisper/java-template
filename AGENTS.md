# AGENTS.md

## Cursor Cloud specific instructions

This is a Gradle (Kotlin DSL) + Java 21 + Spring Boot 4.1 monorepo. Java 21 is
preinstalled and the Gradle wrapper (`./gradlew`, Gradle 8.14) is committed, so
no SDK managers (sdkman/nvm/mise) are needed. All commands run from the repo root.

### Layout
- `packages/common-*` and `packages/biz-scope` — reusable libraries (published as `dev.omni.*`), built as plain JARs.
- `apps/admin-server` — the runnable Spring Boot demo service (H2 file DB + JWT auth). This is the app to run/test end to end.
- `apps/_template` — starter template for new services (also builds/tests, nothing to demo).
- Build conventions live in `buildSrc/src/main/kotlin/*.gradle.kts`; dependency versions in `gradle/libs.versions.toml`.

### Standard commands (see `README.md`)
- Build: `./gradlew build`
- Test: `./gradlew test` (or `./gradlew check` — there is no separate static-analysis/lint plugin; `check` just aggregates compile + tests).
- Run admin-server: `./gradlew :apps:admin-server:bootRun`

### Non-obvious notes
- The first `./gradlew` invocation on a fresh pod downloads the Gradle distribution and all dependencies (~1 min); later builds are cached under `~/.gradle`.
- `bootRun` is a long-running foreground process — start it in a separate tmux session, not inline.
- `admin-server` runs on port **8080** with the `dev` profile active by default (`spring.profiles.active=dev` in `application.yml`).
- In the `dev` profile, `DataInitializer` seeds a default admin user **`admin` / `admin123`** plus roles/menus. It is idempotent (safe to restart).
- The dev DB is H2 in **file** mode at `./data/admin.mv.db` (JDBC `jdbc:h2:file:./data/admin;MODE=MySQL;AUTO_SERVER=TRUE`, user `sa`, empty password), so data persists across restarts. The `data/` and `uploads/` dirs are created at runtime and are git-ignored.
- H2 web console is enabled at `http://localhost:8080/h2-console` (dev only).
- Auth flow: `POST /api/auth/login` returns `data.accessToken` (note: field is `accessToken`, not `token`). Send it as `Authorization: Bearer <token>`. Business APIs (e.g. `POST /api/system/user/list`, `POST /api/system/user`) return 401 without a valid token. CRUD endpoints follow the `BaseController` pattern: `POST /` create, `POST /list`, `POST /page`, `GET/PUT/DELETE /{id}`.
