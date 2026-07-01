# Acceptance Tests

## Build

Backend:

```bash
cd backend
mvn clean test
docker build -t carddav4j-server .
```

Frontend:

```bash
cd frontend
npm install
npm run lint
npm run build
```

## User Flow

1. Open frontend.
2. Register user `alice`.
3. Log in as `alice`.
4. Create address book `Personal`.
5. Add contact `Jane Smith`.
6. Verify contact appears in web UI.
7. Export address book as `.vcf`.
8. Verify exported file contains `BEGIN:VCARD`.

## REST API Flow

1. Register user.
2. Log in.
3. Create address book.
4. Create contact.
5. Fetch contact.
6. Update contact.
7. Delete contact.
8. Confirm deleted contact no longer appears in list.

## CardDAV Flow With Thunderbird

Automated backend coverage exists for the protocol operations, but this manual client test is still required before calling the demo fully client-compatible.

1. Open Thunderbird Address Book.
2. Add CardDAV address book.
3. Use backend CardDAV URL:

   ```text
   https://backend.example.com/dav/alice/addressbooks/personal/
   ```

4. Log in with Alice credentials.
5. Confirm Thunderbird shows contacts created in web UI.
6. Create contact in Thunderbird.
7. Confirm contact appears in web UI.
8. Edit contact in Thunderbird.
9. Confirm web UI shows updated data.
10. Delete contact in Thunderbird.
11. Confirm contact disappears from web UI.

## Filesystem Checks

After creating contacts:

```text
/data/carddav4j/users/alice/addressbooks/personal/contacts/*.vcf
```

Expected:

- one `.vcf` file per contact
- valid vCard syntax
- no raw unsanitized user input in path segments

## ETag Checks

1. Fetch contact through CardDAV.
2. Record ETag.
3. Update contact.
4. Fetch again.
5. ETag must be different.

## Automated CardDAV Checks

Run:

```bash
cd backend
./mvnw -Dtest=CardDavControllerTests test
```

Expected:

- `OPTIONS` returns DAV capabilities.
- `PROPFIND` discovers the principal and address books.
- `PROPFIND` returns requested address book metadata and separates unsupported requested properties.
- `REPORT addressbook-query` returns vCard data.
- `REPORT addressbook-multiget` returns requested contacts and missing-resource statuses.
- `REPORT sync-collection` returns contacts for first sync and only a token for an unchanged follow-up sync.
- `PUT` creates and updates contacts, including conditional `If-Match` and `If-None-Match` behavior.
- `DELETE` removes contacts, including stale ETag protection.
- `MKCOL` creates address books.

## Deployment Checks

1. Backend deploys to Railway.
2. Railway volume persists data after restart.
3. Frontend deploys to Vercel.
4. Vercel frontend can call backend.
5. CORS works only for configured frontend origin.
6. Thunderbird can connect to deployed backend over HTTPS.

## Demo Pass Criteria

The project is demo-ready when:

- web UI manages contacts end-to-end
- CardDAV client can sync contacts end-to-end
- contacts are stored as `.vcf` files
- backend is deployed with persistent storage
- frontend is deployed separately
- README explains how to run and test it
