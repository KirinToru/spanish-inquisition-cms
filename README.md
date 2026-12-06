# Spanish Inquisition CMS

A distributed client-server system for managing internal court records (heretic registrations, sins registry, interrogations, room inventory, and verdict statistics) of the Spanish Inquisition.

[![Java Backend CI](https://github.com/KirinToru/spanish-inquisition-cms/actions/workflows/backend.yml/badge.svg)](https://github.com/KirinToru/spanish-inquisition-cms/actions/workflows/backend.yml)
[![Java](https://img.shields.io/badge/Java-17_Spring_Boot_4-007396?style=flat-square&logo=java)](api/)
[![Holy C](https://img.shields.io/badge/Holy_C-Frontend_GTK3-blue?style=flat-square)](app/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15_Flyway-4169E1?style=flat-square&logo=postgresql)](api/docker-compose.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

## Architecture Overview
- **Backend (`api/`):** Java 17, Spring Boot 4.1.1, Gradle 9.7.1 multi-module build (`sic-common`, `sic-auth`, `sic-core`, `sic-app`) with JWT + RBAC, Flyway V1+V2 migrations, Checkstyle, and Testcontainers.
- **Database:** PostgreSQL 15 Alpine with Flyway schema management and Hibernate `ddl-auto=validate` (see [Database ER Diagram](api/BD.md)).
- **Frontend (`app/`):** Native HolyC desktop client with GTK-3 GUI and raw TCP HTTP/1.1 socket integration.
- **Automation (`.github/workflows/`):** Automated CI (Checkstyle, Testcontainers, Doxygen), semver tag CD releases (`v*.*.*` -> GHCR Docker image + GitHub Release), and PR Jira key validation/sync.

## Quick Start (Docker Compose)
```bash
cd api
cp .env.example .env
# Edit .env and set a secure Base64 SIC_AUTH_JWT_SECRET (min 32 decoded bytes)
docker compose up --build
```

Verify backend availability:
```bash
curl http://localhost:8080/ping
```

## Documentation & Contributing
- [HTTP/1.1 REST API Contract](docs/tech/API.md)
- [Technical Architecture & Doxygen](docs/tech/README.md)
- [Database ER Diagram](api/BD.md)
- [Deployment & CI/CD Guide](docs/deploy/README.md)
- [User Guide](docs/user/README.md)
- [Contributing Guidelines](CONTRIBUTING.md)
- [License](LICENSE)
