# CardDAV Protocol Scope

## Purpose

This document defines the CardDAV behavior needed for a useful demo. The goal is practical client interoperability, not complete RFC coverage on day one.

Current implementation status: core server methods are implemented and covered by automated Spring MVC tests. Manual Thunderbird testing is still pending.

## Related Standards

- WebDAV provides remote resource management over HTTP.
- CardDAV extends WebDAV for address books and contacts.
- vCard defines the contact file format.

## Resource Model

```text
/dav/{username}/
  Principal/home collection for one user

/dav/{username}/addressbooks/
  Container for user's address books

/dav/{username}/addressbooks/{bookSlug}/
  One address book collection

/dav/{username}/addressbooks/{bookSlug}/{contactId}.vcf
  One contact resource
```

## Methods

### OPTIONS

Return allowed methods and DAV capabilities.

Expected headers:

```text
DAV: 1, 3, addressbook
Allow: OPTIONS, PROPFIND, REPORT, PUT, DELETE, MKCOL
```

Implemented.

### PROPFIND

Used by clients to discover principals, address books, resource properties, ETags, and display names.

Support depths:

- `Depth: 0`
- `Depth: 1`

Must return `207 Multi-Status`.

Important properties:

- `displayname`
- `resourcetype`
- `getetag`
- `getcontenttype`
- `getcontentlength`
- `current-user-principal`
- `addressbook-home-set`
- `supported-address-data`
- `supported-report-set`
- `sync-token`
- `getctag`
- `addressbook-description`
- `max-resource-size`

Implemented for:

- `/dav/{username}/`
- `/dav/{username}/addressbooks/`
- `/dav/{username}/addressbooks/{bookSlug}/`

The implementation handles requested properties from the PROPFIND body. Available requested properties are grouped in a `200 OK` propstat, and unknown or unsupported requested properties are grouped in a separate `404 Not Found` propstat.

### REPORT addressbook-query

Used to search or list contacts from an address book.

MVP behavior:

- Return all contacts if no filter is supplied.
- Return matching contacts for simple text filters if easy.
- Include requested properties.
- Include vCard data when requested.

Must return `207 Multi-Status`.

Implemented for address book collections. Current behavior returns all contacts in the address book with ETag, content type, content length, and vCard address data.

### REPORT addressbook-multiget

Used to fetch specific contacts by URL.

MVP behavior:

- Parse requested `href` values.
- Return each existing contact with ETag and vCard data.
- Return `404` status entries for missing contacts if the client expects multistatus entries.

Implemented. Requested contact hrefs are parsed and missing contacts return per-resource `404` entries inside the `207 Multi-Status` response.

### REPORT sync-collection

Used by clients to ask for changes since a previous sync token.

Implemented with a simple collection-token model:

- The response includes a root-level `sync-token`.
- If the client sends no token or a stale token, the server returns all current contacts.
- If the client sends the current token, the server returns no contact payloads and only returns the current token.

This is enough for practical client polling without maintaining a full per-change tombstone log yet.

### PUT

Used to create or update one `.vcf` contact resource.

Rules:

- Require authentication.
- Validate that URL belongs to authenticated user or accessible shared address book.
- Parse vCard.
- Store file atomically where practical.
- Return new ETag.
- Use `201 Created` for new contact.
- Use `204 No Content` for update.
- Respect `If-Match` and `If-None-Match` preconditions.

Implemented for `.vcf` contact resources. The server requires exactly one vCard and rewrites the vCard UID to match the contact id from the URL.

### DELETE

Used to delete one `.vcf` contact resource.

Rules:

- Require authentication.
- Validate write permission.
- Delete file.
- Return `204 No Content`.
- Respect `If-Match` and `If-None-Match` preconditions.

Implemented for `.vcf` contact resources.

### MKCOL

Used to create address book collections.

Implemented for `/dav/{username}/addressbooks/{bookSlug}/`. The display name defaults to the slug.

## ETags

Each contact response should include a stable ETag.

Recommended calculation:

```text
SHA-256(file bytes + lastModifiedMillis)
```

A simpler file-content hash is acceptable. The key rule is: any contact content change must change the ETag.

Conditional requests are implemented for CardDAV writes:

- `If-Match` prevents stale updates or deletes.
- `If-None-Match: *` supports create-only PUT requests.
- Failed preconditions return `412 Precondition Failed`.

## XML Handling

Do not build XML by string concatenation for complex responses.

Use:

- Java XML DOM/StAX APIs, or
- a small XML writer helper that escapes values correctly.

CardDAV XML is namespace-heavy. Keep namespace constants centralized.

## Compatibility Target

First target:

- Thunderbird Address Book

Second target:

- DAVx5

Optional:

- Apple Contacts
- Evolution Contacts
