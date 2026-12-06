# Contributing to Spanish Inquisition CMS

## 1. Branches
Format: `type/JiraKey-Priority-ShortDescription` (always branch from up-to-date `main`).
- `type`: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `ci`
- `JiraKey`: real ticket key matching `ICMSSI-[0-9]+` (never `ICMSSI-XX`)
- `Priority`: `must` or `nice`

Example: `docs/ICMSSI-56-must-latex-swagger-docs`

## 2. Commits
Format: `type(scope): ICMSSI-XX short imperative description in English` (replace `ICMSSI-XX` with real key(s)).

Examples:
- `feat(sic-core): ICMSSI-48 ICMSSI-50 ICMSSI-52 ICMSSI-54 implement core domain API`
- `docs(api): ICMSSI-56 add Swagger UI and concise LaTeX PDF documentation`

## 3. Pull Requests
- Target `main`; never push directly to `main` and never self-merge.
- Assign **KirinToru** as mandatory reviewer.
- All automated checks (`Java Backend CI` and `Jira PR Sync`) must pass before merge.

## 4. Definition of Done (DoD)
1. Jira acceptance criteria fulfilled.
2. `./gradlew clean build --no-daemon` passes (0 compilation errors, 0 failed tests, 0 Checkstyle warnings).
3. `doxygen Doxyfile` passes with 0 warnings (`WARN_AS_ERROR = YES`).
4. Relevant LaTeX docs (`docs/*/*.tex`) updated and recompiled to `.pdf` without auxiliary build files.
5. PR approved by **KirinToru** and merged into `main`.
