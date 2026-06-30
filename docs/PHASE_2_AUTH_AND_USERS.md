# Phase 2: Auth And Users

## Purpose

Phase 2 adds backend-managed users, password hashing, REST auth endpoints, session login for the web UI, and HTTP Basic Auth for future CardDAV clients.

## Delivered

- Spring Security baseline.
- BCrypt password hashing.
- Filesystem-backed user repository at `APP_STORAGE_PATH/users.json`.
- User service implementing Spring Security `UserDetailsService`.
- Register endpoint.
- Login endpoint.
- Logout endpoint.
- Current-user endpoint.
- JSON API error responses.
- HTTP Basic Auth support for protected routes.
- Optional seeded demo users.

## Important Files

```text
backend/src/main/java/com/carddav4j/server/auth/AuthController.java
backend/src/main/java/com/carddav4j/server/auth/SecurityConfig.java
backend/src/main/java/com/carddav4j/server/users/UserService.java
backend/src/main/java/com/carddav4j/server/users/FileUserRepository.java
backend/src/main/java/com/carddav4j/server/users/SeedUsersRunner.java
backend/src/main/java/com/carddav4j/server/shared/ProblemDetailsExceptionHandler.java
```

## REST Endpoints

Public:

```text
GET  /api/health
GET  /actuator/health
POST /api/auth/register
POST /api/auth/login
```

Protected:

```text
POST /api/auth/logout
GET  /api/me
```

## Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "charlie",
    "displayName": "Charlie Example",
    "password": "password123"
  }'
```

Response:

```json
{
  "username": "charlie",
  "displayName": "Charlie Example"
}
```

## Login

```bash
curl -i -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "charlie",
    "password": "password123"
  }'
```

The endpoint authenticates the user and stores the Spring Security context in the HTTP session.

## Basic Auth

Protected endpoints also support HTTP Basic Auth:

```bash
curl -u alice:password123 http://localhost:8080/api/me
```

This is the path future CardDAV clients should use.

## Seed Users

When `APP_SEED_USERS=true`, startup creates:

```text
alice / password123
bob   / password123
```

The seed step is idempotent. Existing users are left unchanged.

Disable in production:

```text
APP_SEED_USERS=false
```

## User Storage

Users are stored in:

```text
APP_STORAGE_PATH/users.json
```

Example:

```json
[
  {
    "username": "alice",
    "displayName": "Alice Example",
    "passwordHash": "$2a$10$...",
    "createdAt": "2026-06-30T00:00:00Z"
  }
]
```

## Verification Completed

- Register returns a user response.
- Duplicate register returns `409`.
- Login accepts valid credentials.
- Login rejects bad credentials with `401`.
- `/api/me` requires auth.
- `/api/me` works with session auth.
- `/api/me` works with HTTP Basic Auth.
- Seed users are created only when enabled.

## Next Phase

Phase 3 should add storage foundations for address books and contacts:

- safe path policy
- address book metadata files
- contact `.vcf` file layout
- ETag service
- filesystem integration tests
