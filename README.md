# Spanish Inquisition CMS

Distributed client-server court management system (Java 17 / Spring Boot 4 backend, PostgreSQL 15 + Flyway, native HolyC GTK-3 client).

[![Java Backend CI](https://github.com/KirinToru/spanish-inquisition-cms/actions/workflows/backend.yml/badge.svg)](https://github.com/KirinToru/spanish-inquisition-cms/actions/workflows/backend.yml)
[![Java](https://img.shields.io/badge/Java-17_Spring_Boot_4-007396?style=flat-square&logo=java)](api/)
[![Holy C](https://img.shields.io/badge/Holy_C-Frontend_GTK3-blue?style=flat-square)](app/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15_Flyway-4169E1?style=flat-square&logo=postgresql)](api/docker-compose.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

## Quick Start
```bash
cd api
cp .env.example .env
docker compose up --build
```

- Default local dev login (`SIC_DEV_SEED_ENABLED=true`): `admin` / `AdminPass1234!` (pre-seeded sample dataset)
- Health check: `http://localhost:8080/ping`
- Swagger UI (OpenAPI 3): `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Documentation (PDF, LaTeX & Mermaid)
- Deployment Guide: [deploy.pdf](docs/deploy/deploy.pdf) ([deploy.tex](docs/deploy/deploy.tex))
- Technical Documentation: [tech.pdf](docs/tech/tech.pdf) ([tech.tex](docs/tech/tech.tex))
- Architecture, ER, Sequence & Domain Diagrams: [docs/tech/diagrams/](docs/tech/diagrams/) (`.mmd` for `mermaid.live` + `.png`)
- User Guide: [user.pdf](docs/user/user.pdf) ([user.tex](docs/user/user.tex))
- Database ER Reference: [api/BD.md](api/BD.md)
- Contributing & License: [CONTRIBUTING.md](CONTRIBUTING.md) | [LICENSE](LICENSE)
