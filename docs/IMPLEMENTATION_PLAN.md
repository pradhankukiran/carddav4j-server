# Implementation Plan

## Phase 0: Project Foundation

Deliver:

- Monorepo directories for `backend` and `frontend`.
- Root `.gitignore`.
- Root `.editorconfig`.
- Root `.env.example`.
- Documentation for repo conventions.

Done when:

- repo structure is ready for backend/frontend implementation.
- generated local data and build outputs are ignored.
- working tree is clean after commit.

## Phase 1: Backend Skeleton

Status: complete.

Deliver:

- Spring Boot project.
- Maven build.
- Dockerfile.
- Health endpoint.
- Config properties for base URL, frontend origin, and storage path.
- Basic test setup.

Done when:

- `mvn test` passes.
- Docker image builds.
- App boots locally.

## Phase 2: Auth And Users

Status: complete.

Deliver:

- Register/login endpoints.
- Password hashing.
- Current-user endpoint.
- Security config.
- Seed users for local demo.

Done when:

- User can register.
- User can log in.
- Protected REST endpoints require auth.
- CardDAV endpoints can authenticate with Basic Auth.

## Phase 3: Filesystem Storage

Status: complete.

Deliver:

- Storage root creation.
- Safe path policy.
- User directories.
- Address book metadata read/write.
- Contact `.vcf` file read/write.
- ETag service.

Done when:

- Tests prove unsafe paths are rejected.
- Address book and contact files persist under storage root.

## Phase 4: REST Address Book And Contact API

Status: complete.

Deliver:

- Address book CRUD.
- Contact CRUD.
- vCard mapping through ez-vcard.
- Import/export `.vcf`.

Done when:

- REST API can create an address book.
- REST API can create, read, update, delete contacts.
- Export returns valid vCard data.
- Import can ingest vCard data.

## Phase 5: Frontend UI

Status: complete.

Deliver:

- Next.js project.
- GOV.UK Design System styles.
- Login/register pages.
- Address book list.
- Contact list.
- Contact form.
- Import/export actions.
- CardDAV settings page.

Done when:

- Browser user can manage address books and contacts end-to-end.
- UI uses backend REST API only.

## Phase 6: CardDAV Core

Status: implemented, manual client smoke pending.

Deliver:

- `OPTIONS`.
- `PROPFIND`.
- `REPORT addressbook-query`.
- `REPORT addressbook-multiget`.
- `REPORT sync-collection`.
- `PUT`.
- `DELETE`.
- CardDAV URL generation.
- XML response tests.

Done when:

- Automated tests cover OPTIONS, PROPFIND, REPORT, PUT, DELETE, and MKCOL.
- Thunderbird can connect and discover the address book.
- Thunderbird can read existing contacts.
- Thunderbird-created contact appears in storage and web UI.
- Web UI-created contact appears in Thunderbird.

Current automated coverage:

- `OPTIONS` advertises DAV and allowed methods.
- `PROPFIND` discovers principal and address book collections.
- `REPORT addressbook-query` returns contact vCards.
- `REPORT addressbook-multiget` returns requested contact vCards and missing-resource entries.
- `REPORT sync-collection` returns contacts for missing or stale tokens and only the token for current tokens.
- `PUT` creates and replaces `.vcf` contacts, including `If-Match` and `If-None-Match` checks.
- `DELETE` removes `.vcf` contacts, including `If-Match` and `If-None-Match` checks.
- `MKCOL` creates address book collections.
- `PROPFIND` returns richer address book metadata and groups unsupported requested properties separately.

## Phase 7: Deployment

Deliver:

- Backend Railway deployment.
- Railway volume config.
- Frontend Vercel deployment.
- Production env vars.
- README deployment section updated with live URLs.

Done when:

- Frontend loads from Vercel.
- Backend health check works on Railway.
- Frontend can call backend.
- Thunderbird can connect to Railway backend URL.

## Phase 8: Polish

Deliver:

- Better error handling.
- Loading and empty states.
- Basic search.
- Client setup instructions.
- Screenshots or short demo video.

Done when:

- Demo flow is clean enough to send to a client.
