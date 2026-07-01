# Backend Module

## Purpose

The backend is a Spring Boot service that exposes:

- REST API for the Next.js UI.
- CardDAV/WebDAV API for contact clients.
- vCard file storage.

## Build Output

The backend should build as a Dockerized Spring Boot application.

Recommended local commands:

```bash
mvn clean test
mvn spring-boot:run
docker build -t carddav4j-server .
```

## Dependencies

Recommended:

- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-validation`
- `spring-boot-starter-actuator`
- `spring-boot-starter-test`
- `ez-vcard`
- `jackson-databind`
- `jackson-dataformat-yaml` or `jackson-dataformat-xml` if needed

Optional:

- `spring-boot-starter-data-jpa`
- H2 or Postgres driver
- Flyway

Avoid implementing vCard parsing by hand.

## Runtime Config

Environment variables:

```text
APP_PUBLIC_BASE_URL=https://carddav4j-backend.up.railway.app
APP_FRONTEND_ORIGIN=https://carddav4j.vercel.app
APP_STORAGE_PATH=/data/carddav4j
APP_AUTH_MODE=local
APP_SEED_USERS=true
```

If app passwords are implemented:

```text
APP_CARDDAV_REALM=CardDAV4J
```

## REST Controllers

REST endpoints should live under `/api`.

Expected controller groups:

- `/api/auth`
- `/api/me`
- `/api/address-books`
- `/api/address-books/{bookId}/contacts`
- `/api/import`
- `/api/export`

## CardDAV Controller

CardDAV endpoints should live under `/dav`.

Recommended URL pattern:

```text
/dav/{username}/
/dav/{username}/addressbooks/
/dav/{username}/addressbooks/{addressBookSlug}/
/dav/{username}/addressbooks/{addressBookSlug}/{contactId}.vcf
```

Methods:

- `OPTIONS`
- `PROPFIND`
- `REPORT`
- `PUT`
- `DELETE`
- `MKCOL`

Implemented CardDAV scope:

- `OPTIONS` capabilities.
- `PROPFIND` principal and address book discovery with requested-property filtering.
- `REPORT addressbook-query`.
- `REPORT addressbook-multiget`.
- `REPORT sync-collection`.
- `PUT` one `.vcf` contact with conditional request handling.
- `DELETE` one `.vcf` contact with conditional request handling.
- `MKCOL` one address book collection.

Implemented address book metadata includes display name, supported address data, supported reports, sync token, collection tag, description, and maximum resource size.

Manual Thunderbird validation is still pending.

## Error Model

REST errors should return JSON problem-style responses:

```json
{
  "code": "CONTACT_NOT_FOUND",
  "message": "Contact was not found",
  "status": 404
}
```

DAV errors should return correct HTTP status codes and XML where clients expect XML.

## Backend Testing

Minimum:

- unit tests for path safety
- unit tests for ETag generation
- unit tests for vCard parsing
- REST controller tests
- CardDAV XML response tests
- filesystem storage integration tests using temp dirs

Target client tests:

- Thunderbird Address Book can discover address book.
- Thunderbird can read contacts.
- Thunderbird can create contact.
- Thunderbird can edit contact.
- Thunderbird can delete contact.
