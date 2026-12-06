# Contributing to Spanish Inquisition CMS

## 1. Branches and Direct Maintainer Commits
- New features and team work go through feature branches from up-to-date `main`: `type/JiraKey-Priority-ShortDescription` (`feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `ci`; real key `ICMSSI-[0-9]+`, never `ICMSSI-XX`; priority `must` or `nice`).
- Example: `feat/ICMSSI-48-must-heretic-registration`
- Minor fixes, refactors, and documentation updates may be committed by the maintainer directly on `main` using a real `ICMSSI-[0-9]+` key.

## 2. Commits
Format: `type(scope): ICMSSI-XX short imperative description in English` (replace `ICMSSI-XX` with real ticket key(s)).

Examples:
- `feat(sic-core): ICMSSI-48 ICMSSI-50 ICMSSI-52 ICMSSI-54 implement core domain API`
- `docs(api): ICMSSI-56 add Mermaid diagrams, DevDataSeeder, and updated PDF docs`

## 3. Pull Requests
- Target `main` for feature branches and team changes; assign **KirinToru** as reviewer.
- All automated checks (`Java Backend CI` and `Jira PR Sync`) must pass before merge.

## 4. Definition of Done (DoD)
1. Jira acceptance criteria fulfilled.
2. `./gradlew clean build --no-daemon` passes (0 compilation errors, 0 failed tests, 0 Checkstyle warnings).
3. `doxygen Doxyfile` passes with 0 warnings (`WARN_AS_ERROR = YES`).
4. Relevant LaTeX docs (`docs/*/*.tex`) and Mermaid diagrams (`docs/tech/diagrams/`) updated and compiled to `.pdf`/`.png` without auxiliary files.
5. Approved and merged into `main` (or verified directly on `main` for minor maintainer doc/maintenance updates).
