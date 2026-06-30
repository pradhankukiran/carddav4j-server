package com.carddav4j.server.addressbook;

import java.time.Instant;

public record AddressBookResponse(
        String id,
        String slug,
        String displayName,
        String description,
        int contactCount,
        String carddavUrl,
        Instant updatedAt
) {
}
