# Frontend Module

## Purpose

The frontend is a Next.js app deployed on Vercel. It gives regular users a web interface for managing address books and contacts.

It is not an admin panel.

## UI System

Use GOV.UK Design System styling and interaction patterns.

Recommended packages:

- `next`
- `react`
- `typescript`
- `govuk-frontend`
- `sass`
- `zod` or similar for form validation if useful

The official GOV.UK Design System is class-based, not a full React component framework. Create small React wrappers for common components:

- button
- input
- textarea
- select
- table
- notification banner
- error summary
- breadcrumbs
- panel

## Pages

Recommended routes:

```text
/login
/register
/address-books
/address-books/new
/address-books/[bookId]
/address-books/[bookId]/contacts/new
/address-books/[bookId]/contacts/[contactId]
/address-books/[bookId]/import
/address-books/[bookId]/export
/settings/carddav
```

## Core Screens

### Login

Fields:

- email or username
- password

Actions:

- log in
- go to register page

### Register

Fields:

- username
- display name
- password

Actions:

- create account
- redirect to address books

### Address Books

Shows:

- address book name
- contact count
- CardDAV URL
- last updated

Actions:

- create address book
- open address book
- copy CardDAV URL
- delete address book

### Contact List

Shows:

- full name
- organization
- email
- phone

Actions:

- add contact
- edit contact
- delete contact
- import `.vcf`
- export `.vcf`

### Contact Form

Fields:

- full name
- given name
- family name
- organization
- title
- email addresses
- phone numbers
- address
- notes

Keep the first version practical. Do not implement every vCard field in the UI.

### CardDAV Settings

Shows:

- server URL
- user-specific discovery URL
- address book URLs
- username
- instructions for Thunderbird/DAVx5

Do not over-explain the product in-app. Keep this as connection details.

## API Client

Create one API wrapper in `lib/api.ts`.

It should:

- read backend base URL from `NEXT_PUBLIC_API_BASE_URL`
- include credentials or bearer token
- normalize errors
- keep fetch calls out of page components where possible

Environment variable:

```text
NEXT_PUBLIC_API_BASE_URL=https://carddav4j-backend.up.railway.app
```

Current implementation:

- API wrapper: `frontend/src/lib/api.ts`
- Session helpers: `frontend/src/lib/session.ts` and `frontend/src/lib/useSession.ts`
- Demo auth: browser `localStorage` stores username/password and sends Basic Auth.
- Production auth hardening is still required before this is more than a demo.

## Frontend Testing

Minimum:

- form validation tests where practical
- smoke test for main pages
- Playwright test for login -> create address book -> create contact

Current status:

- `npm run lint` passes.
- `npm run build` passes.
- Playwright is not installed yet.

Visual checks:

- desktop layout
- mobile layout
- GOV.UK components not broken by custom CSS
