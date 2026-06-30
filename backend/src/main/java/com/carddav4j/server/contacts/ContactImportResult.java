package com.carddav4j.server.contacts;

import java.util.List;

public record ContactImportResult(
        int imported,
        int skipped,
        List<String> errors
) {
    public ContactImportResult {
        errors = errors == null ? List.of() : List.copyOf(errors);
    }
}
