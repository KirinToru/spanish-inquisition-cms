# Deployment & Build Guide

Complete instructions for running, testing, containerizing, and releasing the **Spanish Inquisition CMS** backend and client stack.

---

## Prerequisites

- **Docker & Docker Compose** (required for full-stack startup and Testcontainers integration tests)
- **JDK 17+** (only required for local Gradle builds or running the fat JAR outside Docker)
- **Doxygen** (optional locally, installed automatically in CI/CD)
- **HolyC runtime with GTK-3** (for running the native desktop client in `app/`)

---

## 1. Full Stack via Docker Compose (Recommended)

1. Copy the example environment file and configure your JWT secret:
   ```bash
   cd api
   cp .env.example .env
   ```
2. Generate a secure Base64-encoded 32+ byte JWT secret:
   - **Linux / macOS (OpenSSL):**
     ```bash
     openssl rand -base64 32
     ```
   - **Windows (PowerShell):**
     ```powershell
     [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
     ```
3. Start PostgreSQL 15 and the Spring Boot backend in one command:
   ```bash
   docker compose up --build
   ```
4. Verify health:
   ```bash
   curl http://localhost:8080/ping
   ```
5. Stop containers (add `-v` to wipe persisted PostgreSQL data):
   ```bash
   docker compose down
   ```

---

## 2. Local Backend Development (Database in Docker + Gradle / JAR)

1. Start only PostgreSQL 15:
   ```bash
   docker compose -f api/docker-compose.yml up -d postgres
   ```
2. Export `SIC_AUTH_JWT_SECRET` (required on startup, must decode to at least 32 bytes):
   - **Linux / macOS:**
     ```bash
     export SIC_AUTH_JWT_SECRET="$(openssl rand -base64 32)"
     cd api && ./gradlew :sic-app:bootRun
     ```
   - **Windows (PowerShell):**
     ```powershell
     $env:SIC_AUTH_JWT_SECRET = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
     cd api
     .\gradlew.bat :sic-app:bootRun
     ```

### Building and Running the Fat JAR Directly
Build the executable JAR (located in `api/sic-app/build/libs/sic-app-0.0.1-SNAPSHOT.jar`):
```bash
cd api
./gradlew :sic-app:bootJar --no-daemon
java -jar sic-app/build/libs/sic-app-0.0.1-SNAPSHOT.jar
```

Pre-built JARs can also be downloaded from the GitHub Actions **Java Backend CI** artifact (`api-build-jar`) or from versioned **GitHub Releases**.

---

## 3. Environment Variables Reference

| Variable | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | No | `jdbc:postgresql://localhost:5433/spanish_inquisition` | PostgreSQL JDBC URL (Docker Compose overrides to `postgres:5432`) |
| `SPRING_DATASOURCE_USERNAME` | No | `postgres` | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | No | `mysecretpassword` | PostgreSQL password |
| `SIC_AUTH_JWT_SECRET` | **Yes** | *(empty - fails startup)* | Base64-encoded HMAC-SHA256 signing key (min. 32 decoded bytes) |
| `SIC_AUTH_ACCESS_TTL_SECONDS` | No | `900` | Access JWT lifetime in seconds (15 minutes) |
| `SIC_AUTH_REFRESH_TTL_SECONDS` | No | `604800` | Refresh session lifetime in seconds (7 days, must be >= access TTL) |
| `SIC_AUTH_BOOTSTRAP_ENABLED` | No | `false` | Enables idempotent creation of an initial `ROLE_ADMIN` account on startup |
| `SIC_AUTH_BOOTSTRAP_USERNAME` | If bootstrap enabled | *(empty)* | Initial admin username (max 50 chars) |
| `SIC_AUTH_BOOTSTRAP_EMAIL` | If bootstrap enabled | *(empty)* | Initial admin email (valid email, max 100 chars) |
| `SIC_AUTH_BOOTSTRAP_PASSWORD` | If bootstrap enabled | *(empty)* | Initial admin password (12 to 72 UTF-8 bytes) |

---

## 4. Flyway Migrations and Testing

- **Migrations:** Flyway automatically applies `V1__init_auth_schema.sql` and `V2__init_domain_schema.sql` on startup. Hibernate runs in `ddl-auto=validate` mode and fails fast if JPA mappings drift from PostgreSQL.
- **Running Full Verification Suite (Docker daemon must be running):**
  ```bash
  cd api
  ./gradlew clean build --no-daemon
  ```
  Executes Checkstyle (`maxWarnings = 0`), unit tests, and Testcontainers (`postgres:15-alpine`) integration tests across all 4 modules.

---

## 5. CI/CD Pipelines and GitHub <-> Jira Integration

- **CI (`.github/workflows/backend.yml`):** Runs on every push and PR targeting `main`. Executes `./gradlew clean build --no-daemon`, uploads the executable JAR (`api-build-jar`), generates Doxygen HTML (`WARN_AS_ERROR = YES`), and uploads `doxygen-html`.
- **CD (`.github/workflows/cd.yml`):** Triggered automatically by pushing a semver tag (`v*.*.*`, e.g. `v1.0.0`) or manually via `workflow_dispatch`:
  1. Runs full `./gradlew clean build --no-daemon`.
  2. Generates and archives Doxygen HTML (`spanish-inquisition-cms-doxygen.zip`).
  3. Builds `api/Dockerfile` and publishes `ghcr.io/<owner>/spanish-inquisition-cms-api` (tags `<version>` and `latest`) on `v*.*.*` pushes using the built-in `GITHUB_TOKEN`.
  4. Creates a GitHub Release with generated release notes, attaching the fat JAR and Doxygen archive.
- **Jira Sync (`.github/workflows/jira-sync.yml`):**
  - Works out of the box with zero secrets: validates that every PR includes a valid `ICMSSI-[0-9]+` key (rejecting placeholder `ICMSSI-XX`) and posts/updates a structured summary comment on the PR.
  - Optional repository settings for clickable links and automatic Jira REST API v3 comments:
    - Repository Variable (`Settings -> Secrets and variables -> Actions -> Variables`): `JIRA_BASE_URL` (e.g. `https://your-org.atlassian.net`).
    - Repository Secrets (`Settings -> Secrets and variables -> Actions -> Secrets`): `JIRA_BASE_URL`, `JIRA_USER_EMAIL`, `JIRA_API_TOKEN`.

---

## 6. Frontend Client (HolyC)

Source files reside in `app/`:
- Entry point: `app/basic_window.hc`
- Required runtime assets: `app/font.ttf`, `app/music.wav`
- Connects to `http://127.0.0.1:8080` over native TCP sockets (see [API Contract](../tech/API.md)).

---

## 7. Doxygen Technical Documentation

```bash
cd docs/tech
mkdir -p build
doxygen Doxyfile
```

Open `docs/tech/build/doxygen/html/index.html` in a browser.
