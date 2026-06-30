# Phase 4: REST Address Book And Contact API

## Purpose

Phase 4 exposes the browser-facing REST API for address books and contacts.

The REST API is for the future Next.js frontend. CardDAV clients should still use future `/dav` endpoints.

## Delivered

- Address book CRUD API.
- Contact CRUD API.
- JSON contact request and response models.
- vCard mapping with `ez-vcard`.
- Contact import from multipart `.vcf`.
- Contact export as `text/vcard`.
- REST integration tests with Basic Auth.

## Important Files

```text
backend/src/main/java/com/carddav4j/server/addressbook/AddressBookController.java
backend/src/main/java/com/carddav4j/server/addressbook/AddressBookService.java
backend/src/main/java/com/carddav4j/server/contacts/ContactController.java
backend/src/main/java/com/carddav4j/server/contacts/ContactImportExportController.java
backend/src/main/java/com/carddav4j/server/contacts/ContactService.java
backend/src/main/java/com/carddav4j/server/contacts/VCardContactMapper.java
```

## Address Book Endpoints

```text
GET    /api/address-books
POST   /api/address-books
GET    /api/address-books/{bookId}
PATCH  /api/address-books/{bookId}
DELETE /api/address-books/{bookId}
```

All endpoints require authentication.

Address book responses include:

- id
- slug
- display name
- description
- contact count
- CardDAV URL
- updated timestamp

## Contact Endpoints

```text
GET    /api/address-books/{bookId}/contacts
POST   /api/address-books/{bookId}/contacts
GET    /api/address-books/{bookId}/contacts/{contactId}
PATCH  /api/address-books/{bookId}/contacts/{contactId}
DELETE /api/address-books/{bookId}/contacts/{contactId}
```

Contact list supports a simple search query:

```text
GET /api/address-books/{bookId}/contacts?q=jane
```

Search currently checks:

- full name
- given name
- family name
- organization
- emails
- phones

## Contact JSON Shape

Request:

```json
{
  "fullName": "Jane Smith",
  "givenName": "Jane",
  "familyName": "Smith",
  "emails": ["jane@example.com"],
  "phones": ["+15550101010"],
  "organization": "Example Ltd",
  "notes": "Met at conference"
}
```

Response:

```json
{
  "id": "018f7a3e-6d0d-7b51-9d47-527a0d7f1f21",
  "fullName": "Jane Smith",
  "givenName": "Jane",
  "familyName": "Smith",
  "emails": ["jane@example.com"],
  "phones": ["+15550101010"],
  "organization": "Example Ltd",
  "notes": "Met at conference",
  "etag": "\"abc123\""
}
```

## Import

```text
POST /api/address-books/{bookId}/import
Content-Type: multipart/form-data
file=contacts.vcf
```

Response:

```json
{
  "imported": 2,
  "skipped": 0,
  "errors": []
}
```

Imported contacts keep UUID UIDs when possible. Non-UUID or missing UIDs are replaced with generated UUIDs so filenames remain safe.

## Export

```text
GET /api/address-books/{bookId}/export
```

Response:

```text
Content-Type: text/vcard
Content-Disposition: attachment; filename="{bookId}.vcf"
```

The body contains all contacts from the address book as vCard text.

## Verification Completed

- Address book CRUD requires auth.
- Address book create/list/get/update/delete works.
- Duplicate address book slugs return `409`.
- Contact create/list/search/get/update/delete works.
- Missing contact returns `404`.
- Missing address book returns `404`.
- Contact full name validation returns `400`.
- Import ingests multiple vCards.
- Import skips vCards missing full name.
- Export returns `text/vcard`.

## Next Phase

Phase 5 should add the Next.js frontend:

- login/register screens
- address book list
- contact list
- contact form
- import/export actions
- CardDAV connection details page
