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

Current implementation:

- users are stored in `APP_STORAGE_PATH/users.json`
- passwords are hashed with BCrypt
- `POST /api/auth/register` creates users
- `POST /api/auth/login` authenticates browser users into a server-side session
- `GET /api/me` returns the current user
- HTTP Basic Auth works on protected routes and will be used by CardDAV endpoints
- `APP_SEED_USERS=true` creates `alice/password123` and `bob/password123`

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
