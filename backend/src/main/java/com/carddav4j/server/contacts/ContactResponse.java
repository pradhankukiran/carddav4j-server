package com.carddav4j.server.contacts;

import java.util.List;

public record ContactResponse(
        String id,
        String fullName,
        String givenName,
        String familyName,
        List<String> emails,
        List<String> phones,
        String organization,
        String notes,
        String etag
) {
}
