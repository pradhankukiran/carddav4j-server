package com.carddav4j.server.users;

import java.time.Instant;

public record AppUser(
        String username,
        String displayName,
        String passwordHash,
        Instant createdAt
) {
}
