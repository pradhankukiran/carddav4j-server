# Phase 1: Backend Skeleton

## Purpose

Phase 1 creates the runnable Spring Boot backend that later phases will extend with authentication, filesystem storage, REST resources, and CardDAV protocol behavior.

## Delivered

- Spring Boot backend in `backend/`.
- Java 21 Maven project.
- Spring Boot 4.1.0.
- Web MVC, validation, and actuator dependencies.
- Typed `app.*` configuration properties.
- `/api/health` endpoint for frontend/API smoke checks.
- `/actuator/health` for deployment health checks.
- Maven wrapper.
- Dockerfile for Railway-style container deployment.
- Basic Spring Boot integration test using MockMvc.

## Important Files

```text
backend/pom.xml
backend/Dockerfile
backend/src/main/resources/application.yml
backend/src/main/java/com/carddav4j/server/Carddav4jServerApplication.java
backend/src/main/java/com/carddav4j/server/config/AppProperties.java
backend/src/main/java/com/carddav4j/server/health/HealthController.java
backend/src/test/java/com/carddav4j/server/Carddav4jServerApplicationTests.java
```

## Local Commands

Run tests:

```bash
cd backend
./mvnw test
```

Build the JAR:

```bash
cd backend
./mvnw clean package
```

Run locally:

```bash
cd backend
./mvnw spring-boot:run
```

Build Docker image:

```bash
cd backend
docker build -t carddav4j-server:phase1 .
```

Run Docker image:

```bash
docker run --rm -p 18080:8080 \
  -e APP_PUBLIC_BASE_URL=http://localhost:18080 \
  -e APP_FRONTEND_ORIGIN=http://localhost:3000 \
  -e APP_STORAGE_PATH=/data/carddav4j \
  carddav4j-server:phase1
```

Smoke test:

```bash
curl http://localhost:18080/api/health
curl http://localhost:18080/actuator/health
```

## Current Health Response

`GET /api/health`:

```json
{
  "application": "carddav4j-server",
  "publicBaseUrl": "http://localhost:18080",
  "status": "UP",
  "storagePath": "/data/carddav4j"
}
```

## Configuration

Environment variables:

```text
SERVER_PORT=8080
APP_PUBLIC_BASE_URL=http://localhost:8080
APP_FRONTEND_ORIGIN=http://localhost:3000
APP_STORAGE_PATH=./local-data/carddav4j
APP_SEED_USERS=true
```

## Verification Completed

- `./mvnw test` passed.
- `./mvnw clean package` passed.
- `docker build -t carddav4j-server:phase1 .` passed.
- Docker container responded from `/api/health`.
- Docker container responded from `/actuator/health`.

## Next Phase

Phase 2 should add authentication and users:

- Spring Security dependency.
- register/login REST endpoints.
- password hashing.
- current user endpoint.
- Basic Auth support for future CardDAV clients.
- seed users for local demo.

