# CardDAV4J Server

CardDAV4J Server is a demo-grade Java/Spring Boot CardDAV server with a Next.js web UI.

The goal is to show practical experience with the DAV protocol family without building a CalDAV clone. The app manages address books and contacts, stores contacts as vCard `.vcf` files, exposes CardDAV endpoints for real contact clients, and exposes REST endpoints for the web UI.

## Deployment Shape

```text
Vercel
  Next.js frontend using GOV.UK Design System

Railway
  Dockerized Spring Boot backend
  REST API for frontend
  CardDAV endpoints for contacts clients
  Persistent volume for vCard files
```

CardDAV clients connect directly to the backend:

```text
Thunderbird Address Book / DAVx5 / Apple Contacts
        |
        | CardDAV over HTTPS
        v
Spring Boot backend on Railway
```

## User-Facing Scope

This app does not focus on an admin panel. Regular users use the UI to:

- sign up and log in
- create address books
- add, edit, and delete contacts
- import and export `.vcf` contacts
- copy CardDAV URLs for contact clients
- optionally share address books with another user

## Main Modules

- `frontend`: Next.js app using GOV.UK Design System.
- `backend`: Spring Boot app exposing REST and CardDAV.
- `storage`: backend module responsible for filesystem persistence.
- `carddav`: backend module responsible for DAV/CardDAV XML behavior.
- `docs`: implementation notes and handoff instructions.

## Backend Quick Start

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

Health checks:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/actuator/health
```

Auth smoke test:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"charlie","displayName":"Charlie Example","password":"password123"}'

curl -u charlie:password123 http://localhost:8080/api/me
```

Docker:

```bash
cd backend
docker build -t carddav4j-server:phase1 .
docker run --rm -p 18080:8080 carddav4j-server:phase1
```

## Frontend Quick Start

```bash
cd frontend
npm install
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080 npm run dev
```

The frontend expects the backend REST API at `NEXT_PUBLIC_API_BASE_URL`.

For local demo users, start the backend with `APP_SEED_USERS=true` and sign in with:

```text
alice / password123
bob / password123
```

## Recommended Stack

Frontend:

- Next.js App Router
- TypeScript
- GOV.UK Design System styles
- Server actions or API client layer for backend calls
- Vercel deployment

Backend:

- Java 21 or newer
- Spring Boot 3.x or 4.x depending on generator/library availability
- Spring Security
- Maven
- Docker
- ez-vcard for parsing and writing `.vcf`
- XML handling with standard Java XML APIs or Jackson XML where appropriate

Storage:

- Filesystem storage on Railway persistent volume
- Optional H2/Postgres only for user/session metadata if needed
- vCards remain source-of-truth files

## Documentation Index

- [Product Brief](docs/PRODUCT_BRIEF.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Phase 0 Foundation](docs/PHASE_0_FOUNDATION.md)
- [Phase 1 Backend Skeleton](docs/PHASE_1_BACKEND_SKELETON.md)
- [Phase 2 Auth And Users](docs/PHASE_2_AUTH_AND_USERS.md)
- [Phase 3 Filesystem Storage](docs/PHASE_3_FILESYSTEM_STORAGE.md)
- [Phase 4 REST API](docs/PHASE_4_REST_API.md)
- [Phase 5 Frontend UI](docs/PHASE_5_FRONTEND_UI.md)
- [Backend Module](docs/BACKEND.md)
- [Frontend Module](docs/FRONTEND.md)
- [CardDAV Protocol Scope](docs/CARDDAV_PROTOCOL.md)
- [Data Model and Storage](docs/DATA_MODEL_AND_STORAGE.md)
- [REST API Contract](docs/API_CONTRACT.md)
- [Authentication](docs/AUTHENTICATION.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Implementation Plan](docs/IMPLEMENTATION_PLAN.md)
- [Acceptance Tests](docs/ACCEPTANCE_TESTS.md)
- [Agent Handoff](docs/AGENT_HANDOFF.md)
