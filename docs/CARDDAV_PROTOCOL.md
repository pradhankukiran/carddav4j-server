# CardDAV Protocol Scope

## Purpose

This document defines the CardDAV behavior needed for a useful demo. The goal is practical client interoperability, not complete RFC coverage on day one.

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

### REPORT addressbook-query

Used to search or list contacts from an address book.

MVP behavior:

- Return all contacts if no filter is supplied.
- Return matching contacts for simple text filters if easy.
- Include requested properties.
- Include vCard data when requested.

Must return `207 Multi-Status`.

### REPORT addressbook-multiget

Used to fetch specific contacts by URL.

MVP behavior:

- Parse requested `href` values.
- Return each existing contact with ETag and vCard data.
- Return `404` status entries for missing contacts if the client expects multistatus entries.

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

### DELETE

Used to delete one `.vcf` contact resource.

Rules:

- Require authentication.
- Validate write permission.
- Delete file.
- Return `204 No Content`.

### MKCOL

Used to create address book collections.

For first version, prefer creating address books through REST/UI. Add MKCOL support only if a client requires it.

## ETags

Each contact response should include a stable ETag.

Recommended calculation:

```text
SHA-256(file bytes + lastModifiedMillis)
```

A simpler file-content hash is acceptable. The key rule is: any contact content change must change the ETag.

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

