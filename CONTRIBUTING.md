# Contributing to Spanish Inquisition CMS

Follow these guidelines for branches, commits, pull requests, and Jira traceability.

## 1. Branch Naming Convention
Branches must follow:
```text
type/JiraKey-Priority-ShortDescription
```
- **Type**: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `ci`
- **JiraKey**: Real Jira ticket key matching `ICMSSI-[0-9]+` (never use placeholder `ICMSSI-XX`)
- **Priority**: `must` (core requirements) or `nice` (secondary features)
- **ShortDescription**: kebab-case summary

Examples:
- `feat/ICMSSI-48-must-heretic-registration-api`
- `docs/ICMSSI-56-must-doxygen-and-api-contract`

## 2. Starting Work
Always branch from an up-to-date `main`:
```bash
git checkout main
git pull origin main
git checkout -b <branch-name>
```

## 3. Commit Messages (Conventional Commits + Jira Key)
Format:
```text
type(scope): ICMSSI-XX short imperative description in English
```
Replace `ICMSSI-XX` with one or more real Jira keys (`ICMSSI-[0-9]+`).

Examples:
- `feat(sic-core): ICMSSI-48 ICMSSI-50 ICMSSI-52 ICMSSI-54 implement core domain API`
- `docs(api): ICMSSI-56 add Doxygen and API contract`
- `fix(sic-auth): ICMSSI-56 reject expired refresh tokens during rotation`

## 4. Pull Requests (PRs) and Automated Checks
- **Target:** `main`
- **Policy:** Never push directly to `main` and never self-merge.
- **Reviewer:** Add **KirinToru** as a mandatory reviewer.
- **Automated CI (`Java Backend CI`):** Every PR runs `./gradlew clean build --no-daemon` (Checkstyle with 0 warnings, unit tests, Testcontainers PostgreSQL 15 integration tests) and Doxygen verification (`WARN_AS_ERROR = YES`).
- **Automated Jira Check (`Jira PR Sync`):** Every PR must reference at least one valid `ICMSSI-[0-9]+` key in the branch name, PR title, or commits, and must not contain the placeholder `ICMSSI-XX`.
- Merge occurs only after approval by **KirinToru** and all checks passing.

## 5. Definition of Done (DoD)
A task is **Done** when:
1. Jira acceptance criteria are fulfilled.
2. Backend passes `./gradlew clean build --no-daemon` (0 compilation errors, 0 failed tests, 0 Checkstyle warnings) and Doxygen builds with 0 warnings.
3. Frontend compiles and runs cleanly when `app/` is modified.
4. Relevant documentation (`docs/tech/API.md`, `docs/deploy/README.md`, `docs/tech/README.md`, `docs/user/README.md`) is updated.
5. PR is approved by **KirinToru** and merged into `main`.
