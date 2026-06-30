# Authentication

## Goal

Support both browser login and CardDAV client login without making the first version complicated.

## Recommended MVP

Use username and password accounts managed by the backend.

Browser UI:

- login form posts to REST endpoint
- backend creates HTTP-only session cookie
- frontend uses cookie-authenticated REST calls

CardDAV clients:

- use HTTP Basic Auth
- same username/password as web login for MVP

## Security Notes

Passwords must be hashed using BCrypt or Argon2.

Do not store plaintext passwords in:

- files
- logs
- frontend state
- URL query strings

## Later Improvement

Add app-specific passwords for CardDAV clients.

Reason:

- Thunderbird/DAVx5 need long-lived credentials.
- Users may want to revoke device access without changing their main password.

Future model:

```json
{
  "id": "app-password-id",
  "label": "Thunderbird on laptop",
  "hash": "...",
  "createdAt": "2026-06-30T00:00:00Z",
  "lastUsedAt": "2026-06-30T00:00:00Z"
}
```

## CORS

Allow only the configured Vercel frontend origin:

```text
APP_FRONTEND_ORIGIN=https://carddav4j.vercel.app
```

Do not use wildcard CORS with credentials.

## Authorization

Users can access:

- their own profile
- their own address books
- their own contacts
- address books shared with them, if sharing is implemented

Write operations require write permission.

