# Agent Handoff

## Current Intent

Build a portfolio/demo app named CardDAV4J Server.

It should be a Java/Spring Boot CardDAV server with a Next.js frontend. It is related to CalDAV work but is not the same requested CalDAV server.

## Important Decisions Already Made

- Use CardDAV, not CalDAV.
- Frontend is Next.js on Vercel.
- Frontend uses GOV.UK Design System.
- Backend is Spring Boot.
- Backend is Dockerized and deployed to Railway.
- Backend stores contacts as `.vcf` files.
- Backend uses Railway persistent volume.
- UI is for regular users, not admins.
- Admin setup is intentionally minimal.
- CardDAV clients connect directly to the Railway backend.

## Recommended First Implementation Step

The repo structure now exists:

```text
carddav4j-server/
  backend/
  frontend/
  docs/
```

The backend skeleton, auth, filesystem storage, REST address book/contact APIs, and Next.js frontend UI now exist. Next implement Phase 6 CardDAV core:

1. Add DAV route handling under `/dav`.
2. Implement `OPTIONS`.
3. Implement `PROPFIND` discovery responses.
4. Implement `REPORT addressbook-query`.
5. Implement `REPORT addressbook-multiget`.
6. Implement CardDAV `PUT` and `DELETE`.
7. Smoke test with Thunderbird.

## Keep Scope Tight

Do not start by building advanced CardDAV sync, sharing, or admin features.

Build in this order:

1. CardDAV methods needed by Thunderbird.
2. Deployment.
3. Polish and tests.

## Naming

Display name:

```text
CardDAV4J Server
```

Repo name:

```text
carddav4j-server
```

Backend artifact:

```text
carddav4j-server
```

Frontend package:

```text
carddav4j-web
```

## Client Demo Pitch

Use this wording:

```text
I built CardDAV4J Server as a Spring Boot implementation in the same DAV protocol family as CalDAV. It is not a clone of your requested CalDAV server. It demonstrates the relevant backend skills: DAV-style XML endpoints, Basic Auth, filesystem-backed vCard storage, ETags, Docker deployment, and real client sync with Thunderbird.
```

## Risks

- CardDAV client compatibility can take longer than normal REST work.
- XML namespace bugs can break client discovery.
- Railway filesystem data must live on a volume.
- Cross-domain cookie auth between Vercel and Railway needs careful settings.
- GOV.UK Design System is not a full React component kit, so wrappers are needed.
- Frontend demo auth currently stores Basic Auth credentials in browser `localStorage`.

## Useful Search Terms For Future Agent

- CardDAV RFC 6352
- WebDAV PROPFIND multistatus
- vCard RFC 6350
- Thunderbird CardDAV address book
- ez-vcard Java
- Spring Boot Basic Auth
- Railway Docker volume
- GOV.UK Design System Next.js
