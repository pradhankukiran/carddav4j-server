# Phase 3: Filesystem Storage

## Purpose

Phase 3 adds the filesystem layer that future REST and CardDAV endpoints will use for address books and contacts.

This phase does not expose new public API endpoints. It creates tested backend storage primitives.

## Delivered

- Storage root initialization.
- Safe path policy for usernames, address book slugs, and contact IDs.
- Address book metadata model.
- Filesystem-backed address book metadata repository.
- Contact `.vcf` file repository.
- SHA-256 based contact ETags.
- Filesystem integration tests with temporary directories.

## Important Files

```text
backend/src/main/java/com/carddav4j/server/storage/StoragePaths.java
backend/src/main/java/com/carddav4j/server/storage/StorageRootInitializer.java
backend/src/main/java/com/carddav4j/server/addressbook/FileAddressBookRepository.java
backend/src/main/java/com/carddav4j/server/addressbook/AddressBookMetadata.java
backend/src/main/java/com/carddav4j/server/contacts/FileContactRepository.java
backend/src/main/java/com/carddav4j/server/contacts/ContactEtagService.java
```

## Storage Layout

Address book metadata:

```text
APP_STORAGE_PATH/users/{username}/addressbooks/{slug}/addressbook.json
```

Contacts:

```text
APP_STORAGE_PATH/users/{username}/addressbooks/{slug}/contacts/{contactId}.vcf
```

Example:

```text
/data/carddav4j/users/alice/addressbooks/personal/addressbook.json
/data/carddav4j/users/alice/addressbooks/personal/contacts/018f7a3e-6d0d-7b51-9d47-527a0d7f1f21.vcf
```

## Path Policy

Filesystem paths must go through `StoragePaths`.

Allowed usernames:

```text
^[a-zA-Z0-9._-]{3,64}$
```

Allowed address book slugs:

```text
^[a-zA-Z0-9._-]{1,80}$
```

Contact IDs must be UUIDs.

Resolved paths are normalized and checked to remain under the configured storage root.

## Address Book Metadata

`addressbook.json` stores:

```json
{
  "id": "personal",
  "slug": "personal",
  "displayName": "Personal",
  "description": "Personal contacts",
  "ownerUsername": "alice",
  "createdAt": "2026-06-30T00:00:00Z",
  "updatedAt": "2026-06-30T00:00:00Z",
  "shares": []
}
```

The repository can:

- save metadata
- read one address book
- list address books for an owner
- delete an address book directory

## Contact Files

Contacts are stored as raw vCard text. Phase 4 should add JSON-to-vCard mapping through `ez-vcard`.

The repository can:

- save a contact file
- read one contact
- list contact files
- delete a contact file

Each returned contact includes:

- contact ID
- raw vCard text
- ETag
- filesystem last-modified timestamp

## ETags

ETags are generated from the vCard content using SHA-256 and returned as quoted strings.

Any content change produces a new ETag.

## Verification Completed

- Unsafe usernames are rejected.
- Unsafe address book slugs are rejected.
- Non-UUID contact IDs are rejected.
- Address book metadata persists to disk.
- Contact `.vcf` files persist to disk.
- Contact updates change ETags.
- Address book and contact deletes remove files.

## Next Phase

Phase 4 should add REST endpoints for browser/frontend usage:

- address book CRUD
- contact CRUD
- JSON contact request/response models
- vCard mapping with `ez-vcard`
- import/export `.vcf`
