package com.carddav4j.server.contacts;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ContactFields(
        @NotBlank String fullName,
        String givenName,
        String familyName,
        List<String> emails,
        List<String> phones,
        String organization,
        String notes
) {
    public ContactFields {
        emails = cleanList(emails);
        phones = cleanList(phones);
    }

    private static List<String> cleanList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .toList();
    }
}
