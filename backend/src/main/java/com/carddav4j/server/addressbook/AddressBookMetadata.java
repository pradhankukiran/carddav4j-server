package com.carddav4j.server.addressbook;

import java.time.Instant;
import java.util.List;

public record AddressBookMetadata(
        String id,
        String slug,
        String displayName,
        String description,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt,
        List<AddressBookShare> shares
) {
    public AddressBookMetadata {
        shares = shares == null ? List.of() : List.copyOf(shares);
    }
}
