package com.carddav4j.server.contacts;

import java.time.Instant;

public record ContactResource(
        String id,
        String vcard,
        String etag,
        Instant lastModified
) {
}
