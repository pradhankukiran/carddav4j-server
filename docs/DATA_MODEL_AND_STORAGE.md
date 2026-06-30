# Data Model And Storage

## Storage Goal

Contacts are stored as vCard `.vcf` files on disk. Metadata is stored as JSON files. This keeps the project close to the DAV server model and easy to inspect.

## Root Layout

Storage root comes from:

```text
APP_STORAGE_PATH=/data/carddav4j
```

Recommended layout:

```text
/data/carddav4j/
  users/
    alice/
      user.json
      addressbooks/
        personal/
          addressbook.json
          contacts/
            018f7a3e-6d0d-7b51-9d47-527a0d7f1f21.vcf
            018f7a40-1835-72ff-8ea9-b472c52468ce.vcf
    bob/
      user.json
      addressbooks/
        personal/
          addressbook.json
          contacts/
```

## User Metadata

`user.json`:

```json
{
  "username": "alice",
  "displayName": "Alice Example",
  "passwordHash": "...",
  "createdAt": "2026-06-30T00:00:00Z"
}
```

If users are stored in a database, this file can be omitted. Keep the contact files on disk either way.

## Address Book Metadata

`addressbook.json`:

```json
{
  "id": "personal",
  "slug": "personal",
  "displayName": "Personal",
  "description": "Alice's personal contacts",
  "ownerUsername": "alice",
  "createdAt": "2026-06-30T00:00:00Z",
  "updatedAt": "2026-06-30T00:00:00Z",
  "shares": []
}
```

Optional sharing:

```json
{
  "principal": "bob",
  "permission": "read-write"
}
```

## Contact Resource

Each contact is one `.vcf` file.

Filename:

```text
{contactId}.vcf
```

Use UUIDv7 or UUIDv4. Keep filenames independent from contact names.

Example:

```text
018f7a3e-6d0d-7b51-9d47-527a0d7f1f21.vcf
```

## vCard Example

```text
BEGIN:VCARD
VERSION:3.0
UID:018f7a3e-6d0d-7b51-9d47-527a0d7f1f21
FN:Jane Smith
N:Smith;Jane;;;
EMAIL:jane@example.com
TEL:+15550101010
END:VCARD
```

## Path Safety

Never concatenate raw user input into filesystem paths.

Rules:

- usernames must match `^[a-zA-Z0-9._-]{3,64}$`
- slugs must match `^[a-zA-Z0-9._-]{1,80}$`
- contact IDs must be UUIDs or generated IDs
- normalize paths and verify they remain under the storage root

## Atomic Writes

For contact writes:

1. Write to temporary file in same directory.
2. fsync if practical.
3. Move temp file to target path with atomic replace if supported.

## Deletion

MVP can hard-delete `.vcf` files.

If sync-token support is later added, keep a tombstone log:

```text
addressbooks/personal/deleted.jsonl
```

Each line:

```json
{"contactId":"...","deletedAt":"2026-06-30T00:00:00Z"}
```

