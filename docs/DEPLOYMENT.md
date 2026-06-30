# Deployment

## Target Hosting

Frontend:

- Vercel
- Next.js

Backend:

- Railway
- Dockerized Spring Boot service
- Railway persistent volume for contact files

## Backend Dockerfile

Recommended multi-stage Dockerfile:

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV SERVER_PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Railway Backend Env Vars

```text
SERVER_PORT=8080
APP_PUBLIC_BASE_URL=https://carddav4j-backend.up.railway.app
APP_FRONTEND_ORIGIN=https://carddav4j.vercel.app
APP_STORAGE_PATH=/data/carddav4j
APP_SEED_USERS=false
```

Attach Railway volume at:

```text
/data
```

Then the app stores data at:

```text
/data/carddav4j
```

## Vercel Frontend Env Vars

```text
NEXT_PUBLIC_API_BASE_URL=https://carddav4j-backend.up.railway.app
```

If using cookie auth across domains, configure:

- HTTPS only cookies
- SameSite=None
- Secure=true
- backend CORS with credentials

JWT can be simpler for a demo, but HTTP-only cookies are better for browser security.

## Local Development

Recommended `docker-compose.yml` later:

```yaml
services:
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      APP_PUBLIC_BASE_URL: http://localhost:8080
      APP_FRONTEND_ORIGIN: http://localhost:3000
      APP_STORAGE_PATH: /data/carddav4j
      APP_SEED_USERS: "true"
    volumes:
      - ./local-data:/data/carddav4j

  frontend:
    build: ./frontend
    ports:
      - "3000:3000"
    environment:
      NEXT_PUBLIC_API_BASE_URL: http://localhost:8080
```

For faster local frontend dev, run Next.js directly with `npm run dev` instead of Docker.

## Health Checks

Backend:

```text
GET /actuator/health
```

Frontend:

```text
GET /
```

## Deployment Checklist

- Backend builds in Docker.
- Backend starts on Railway.
- Railway volume is mounted.
- `/actuator/health` works.
- Vercel frontend can call backend REST API.
- CORS allows Vercel origin.
- CardDAV URL is HTTPS.
- Thunderbird can authenticate to backend.

