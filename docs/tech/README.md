# Spanish Inquisition CMS - Technical Documentation

Technical architecture overview for the **Internal Court Management System of the Spanish Inquisition** (Spanish Inquisition CMS).

---

## 1. Multi-Module Backend Architecture

The Java 17 / Spring Boot 4.1.1 backend resides under `api/` as a 4-module Gradle 9.7.1 build (`group = com.sic`):

- **`sic-common`**: Shared contracts with zero domain or auth coupling. Provides `AuthenticatedAccount` (principal abstraction), domain exceptions (`BadRequestException`, `ResourceNotFoundException`, `ConflictException`), flat `ApiError`, and `GlobalExceptionHandler`.
- **`sic-auth`**: Stateless HS256 JWT authentication and PostgreSQL-backed refresh token rotation (`users`, `refresh_tokens`), BCrypt password hashing, optional `AdminBootstrap`, and `SecurityConfig` RBAC rules with flat `ApiError` responses for `401` and `403`.
- **`sic-core`**: Vertical domain packages decoupled from `sic-auth`:
  - `com.sic.core.controller`: Public health check (`PingController`).
  - `com.sic.core.heretic`: Heretics, cataloged sins, `heretic_sins`, Criteria filtering, and verdict updates.
  - `com.sic.core.interrogation`: Presiding inquisitors, interrogation scheduling with room time-slot collision checks, and scribe transcripts.
  - `com.sic.core.inventory`: Interrogation rooms, central equipment items, and room inventory assignments with availability filtering.
  - `com.sic.core.statistics`: Database-side `COUNT` and `GROUP BY` aggregations for verdicts, baptisms, interrogations, and heresy types.
- **`sic-app`**: Executable Spring Boot assembly (`ApiApplication`), Flyway SQL migrations, `application.properties`, and Testcontainers integration test suite.

---

## 2. Database Schema and Flyway Migrations

PostgreSQL 15 schema versioning is enforced by Flyway with Hibernate set to `spring.jpa.hibernate.ddl-auto=validate`:

- `api/sic-app/src/main/resources/db/migration/V1__init_auth_schema.sql`: `users` and `refresh_tokens` tables and indexes.
- `api/sic-app/src/main/resources/db/migration/V2__init_domain_schema.sql`: 9 core domain tables (`inquisitors`, `sins`, `heretics`, `interrogation_rooms`, `inventory_items`, `heretic_sins`, `interrogations`, `room_inventory`, `interrogation_records`) with foreign keys, `CHECK` constraints, unique constraints, and indexes.
- Entity-relationship diagram: see `api/BD.md` (synchronized 1:1 with V1 and V2).

---

## 3. Quality Assurance, Testing, and CI/CD

- **Static Analysis (Checkstyle):** Configured across all 4 Gradle submodules in `api/config/checkstyle/checkstyle.xml` with `maxWarnings = 0`.
- **Unit and Integration Tests:** JUnit 5 unit tests in `sic-common`, `sic-auth`, and `sic-core`, plus end-to-end `@SpringBootTest` + MockMvc integration tests in `sic-app` backed by Testcontainers (`postgres:15-alpine`) running real Flyway V1+V2 migrations and `ddl-auto=validate`.
- **Client Integration:** Native HolyC GTK-3 client (`app/basic_window.hc`) communicates over raw TCP sockets using HTTP/1.1 JSON payloads documented in the API contract.
- **CI/CD and Jira Automation:**
  - `.github/workflows/backend.yml`: Gradle build (Checkstyle + Testcontainers + JAR) and Doxygen verification (`WARN_AS_ERROR = YES`).
  - `.github/workflows/cd.yml`: Tag-triggered (`v*.*.*`) Docker image publishing to GHCR and GitHub Release creation with JAR + Doxygen HTML zip.
  - `.github/workflows/jira-sync.yml`: PR Jira key validation (`ICMSSI-[0-9]+`) and automated PR/Jira linking.

---

## 4. Generating Doxygen Documentation

Run Doxygen from `docs/tech/`:

```bash
cd docs/tech
mkdir -p build
doxygen Doxyfile
```

Generated HTML is written to `docs/tech/build/doxygen/html/index.html` (ignored by Git via `.gitignore`). The configuration enforces `WARN_AS_ERROR = YES` so documentation regressions fail CI.

---

## 5. Technical References

- HTTP/1.1 REST API Contract: [API.md](API.md)
- Database ER Diagram: `api/BD.md`
- Doxygen Configuration: `docs/tech/Doxyfile`
- Architecture Class Diagram: `docs/tech/class_diagram.png`
