# Product Brief

## Name

CardDAV4J Server

## One-Line Description

A Spring Boot CardDAV server with a Next.js user interface for managing address books and syncing contacts with CardDAV clients.

## Why This Exists

The app demonstrates Java/Spring Boot skill in the same protocol family as CalDAV, but it is not a CalDAV server. It implements CardDAV, which is the contact/address-book sibling of CalDAV.

```text
WebDAV
  CalDAV  = calendars
  CardDAV = contacts
```

## Target Demo

A reviewer should be able to:

1. Open the web UI.
2. Create an account or use seeded users.
3. Create an address book.
4. Add contacts in the web UI.
5. Copy the CardDAV URL.
6. Connect Thunderbird Address Book or DAVx5 to that URL.
7. See contacts sync.
8. Create or edit a contact in the client.
9. See the change reflected in the web UI.

## Non-Goals

- Do not build a full admin dashboard.
- Do not build CalDAV/calendar support.
- Do not implement every CardDAV RFC edge case in the first version.
- Do not make the Next.js UI the source of truth. It is a client of the backend.
- Do not store contacts only in a database. vCard files are the source of truth.

## MVP Features

- User login.
- Address book CRUD.
- Contact CRUD.
- vCard import/export.
- Filesystem-backed `.vcf` storage.
- ETags for sync correctness.
- Core CardDAV endpoints.
- Thunderbird-compatible happy path.
- Dockerized backend.
- Vercel frontend deployment.
- Railway backend deployment with persistent volume.

## Optional Features

- Address book sharing between users.
- App-specific CardDAV passwords.
- DAVx5 compatibility tests.
- Bulk import preview and validation.
- Contact search in the web UI.
- Audit log for contact changes.

