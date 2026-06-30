# REST API Contract

## Purpose

The REST API is for the Next.js frontend. CardDAV clients must use `/dav`, not these endpoints.

Base path:

```text
/api
```

## Auth

### POST /api/auth/register

Request:

```json
{
  "username": "alice",
  "displayName": "Alice Example",
  "password": "correct horse battery staple"
}
```

Response:

```json
{
  "username": "alice",
  "displayName": "Alice Example"
}
```

### POST /api/auth/login

Request:

```json
{
  "username": "alice",
  "password": "correct horse battery staple"
}
```

Response:

```json
{
  "username": "alice",
  "displayName": "Alice Example"
}
```

The backend stores the Spring Security context in the HTTP session for browser clients.

Protected API routes also support HTTP Basic Auth for DAV-style clients.

### POST /api/auth/logout

Ends the current web session.

Response:

```text
204 No Content
```

### GET /api/me

Response:

```json
{
  "username": "alice",
  "displayName": "Alice Example"
}
```

## Address Books

### GET /api/address-books

Response:

```json
[
  {
    "id": "personal",
    "slug": "personal",
    "displayName": "Personal",
    "contactCount": 12,
    "carddavUrl": "https://backend.example.com/dav/alice/addressbooks/personal/",
    "updatedAt": "2026-06-30T00:00:00Z"
  }
]
```

### POST /api/address-books

Request:

```json
{
  "displayName": "Personal",
  "slug": "personal",
  "description": "Personal contacts"
}
```

Response:

```json
{
  "id": "personal",
  "slug": "personal",
  "displayName": "Personal",
  "carddavUrl": "https://backend.example.com/dav/alice/addressbooks/personal/"
}
```

### GET /api/address-books/{bookId}

Returns one address book.

### PATCH /api/address-books/{bookId}

Updates display name or description.

### DELETE /api/address-books/{bookId}

Deletes the address book and contacts.

## Contacts

### GET /api/address-books/{bookId}/contacts

Query params:

```text
q=optional search text
```

Response:

```json
[
  {
    "id": "018f7a3e-6d0d-7b51-9d47-527a0d7f1f21",
    "fullName": "Jane Smith",
    "emails": ["jane@example.com"],
    "phones": ["+15550101010"],
    "organization": "Example Ltd",
    "etag": "\"abc123\""
  }
]
```

### POST /api/address-books/{bookId}/contacts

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
  "etag": "\"abc123\""
}
```

### GET /api/address-books/{bookId}/contacts/{contactId}

Returns one contact as JSON.

### PATCH /api/address-books/{bookId}/contacts/{contactId}

Updates one contact.

### DELETE /api/address-books/{bookId}/contacts/{contactId}

Deletes one contact.

## Import And Export

### POST /api/address-books/{bookId}/import

Multipart file field:

```text
file
```

Accepted:

- `.vcf`
- `text/vcard`
- `text/x-vcard`

Response:

```json
{
  "imported": 10,
  "skipped": 1,
  "errors": []
}
```

### GET /api/address-books/{bookId}/export

Returns:

```text
Content-Type: text/vcard
Content-Disposition: attachment; filename="personal.vcf"
```

Body contains one or more vCards.
