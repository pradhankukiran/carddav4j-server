# Architecture

## System View

```text
Browser
  |
  | HTTPS
  v
Next.js frontend on Vercel
  |
  | JSON REST API
  v
Spring Boot backend on Railway
  |
  | filesystem API
  v
Railway persistent volume

CardDAV clients
  |
  | HTTPS CardDAV/WebDAV
  v
Spring Boot backend on Railway
```

## Backend Responsibilities

The backend owns:

- users and authentication
- address books
- contact data
- vCard parsing/serialization
- CardDAV/WebDAV XML endpoints
- REST API for the web frontend
- persistence to Railway volume
- CORS rules for the Vercel frontend

## Frontend Responsibilities

The frontend owns:

- user login screens
- address book management screens
- contact list and contact forms
- import/export screens
- copying CardDAV connection details
- GOV.UK Design System UI composition

The frontend must not implement CardDAV. It only calls the backend REST API.

## Storage Responsibilities

The storage layer owns:

- safe path construction
- user directory creation
- address book metadata files
- contact `.vcf` files
- stable resource IDs
- ETag calculation
- atomic writes where practical

## Recommended Backend Package Shape

```text
com.carddav4j.server
  auth
    AuthController
    SecurityConfig
    UserService
    PasswordService
  users
    User
    UserRepository
  addressbook
    AddressBook
    AddressBookController
    AddressBookService
    AddressBookMetadata
  contact
    ContactController
    ContactService
    ContactSummary
    VCardMapper
  carddav
    CardDavController
    DavRequestParser
    DavResponseWriter
    PropfindHandler
    AddressbookQueryHandler
    AddressbookMultigetHandler
    DavXml
  storage
    StorageProperties
    FileStorageService
    PathPolicy
    EtagService
  shared
    ApiError
    ProblemDetailsExceptionHandler
```

## Recommended Frontend Shape

```text
frontend
  app
    login
    register
    address-books
    address-books/[bookId]
    address-books/[bookId]/contacts/[contactId]
    import
    settings
  components
    govuk
    layout
    contacts
  lib
    api.ts
    auth.ts
    routes.ts
  styles
    globals.scss
```

## Key Design Rules

- CardDAV URLs must remain stable after creation.
- Contact resource URLs should end in `.vcf`.
- ETags must change when a contact changes.
- Deleted contacts must stop appearing in multiget/query responses.
- The filesystem path must never be built from raw user input without validation.
- The web UI must use REST endpoints, not filesystem access.
- CardDAV clients use Basic Auth or app passwords.
- Browser users can use cookie/session auth or JWT, but backend should keep CardDAV auth simple.

