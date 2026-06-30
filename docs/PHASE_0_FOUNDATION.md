# Phase 0: Project Foundation

## Purpose

Phase 0 prepares the repository so another agent or developer can start building the backend and frontend without guessing the project shape.

No application runtime is expected in this phase.

## Deliverables

- root `.gitignore`
- root `.editorconfig`
- root `.env.example`
- `backend/` placeholder
- `frontend/` placeholder
- documentation links updated

## Repository Shape

```text
carddav4j-server/
  backend/
  frontend/
  docs/
  .editorconfig
  .env.example
  .gitignore
  README.md
```

## Conventions

Backend:

- Java 21
- Maven
- Spring Boot
- Docker deployment to Railway
- backend runtime data goes under `APP_STORAGE_PATH`

Frontend:

- Next.js
- TypeScript
- GOV.UK Design System
- Vercel deployment
- backend URL comes from `NEXT_PUBLIC_API_BASE_URL`

Local data:

- use `local-data/`
- do not commit generated `.vcf` files

## Done Criteria

- repo has backend/frontend directories
- local generated files are ignored
- docs explain what Phase 0 means
- working tree is clean after commit

