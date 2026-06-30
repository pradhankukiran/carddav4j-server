package com.carddav4j.server.storage;

import com.carddav4j.server.config.AppProperties;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class StoragePaths {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,64}$");
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{1,80}$");

    private final Path root;

    public StoragePaths(AppProperties appProperties) {
        this.root = Path.of(appProperties.storagePath()).toAbsolutePath().normalize();
    }

    public Path root() {
        return root;
    }

    public Path usersRoot() {
        return insideRoot(root.resolve("users"));
    }

    public Path userRoot(String username) {
        return insideRoot(usersRoot().resolve(normalizeUsername(username)));
    }

    public Path addressBooksRoot(String username) {
        return insideRoot(userRoot(username).resolve("addressbooks"));
    }

    public Path addressBookRoot(String username, String slug) {
        return insideRoot(addressBooksRoot(username).resolve(normalizeSlug(slug)));
    }

    public Path addressBookMetadataFile(String username, String slug) {
        return insideRoot(addressBookRoot(username, slug).resolve("addressbook.json"));
    }

    public Path contactsRoot(String username, String slug) {
        return insideRoot(addressBookRoot(username, slug).resolve("contacts"));
    }

    public Path contactFile(String username, String slug, String contactId) {
        return insideRoot(contactsRoot(username, slug).resolve(normalizeContactId(contactId) + ".vcf"));
    }

    public String normalizeUsername(String username) {
        String normalized = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(normalized).matches()) {
            throw new StoragePathException("Username must be 3-64 letters, numbers, dots, underscores, or hyphens");
        }
        return normalized;
    }

    public String normalizeSlug(String slug) {
        String normalized = slug == null ? "" : slug.trim();
        if (!SLUG_PATTERN.matcher(normalized).matches()) {
            throw new StoragePathException("Address book slug must be 1-80 letters, numbers, dots, underscores, or hyphens");
        }
        return normalized;
    }

    public String normalizeContactId(String contactId) {
        String normalized = contactId == null ? "" : contactId.trim();
        try {
            return UUID.fromString(normalized).toString();
        } catch (IllegalArgumentException exception) {
            throw new StoragePathException("Contact id must be a UUID");
        }
    }

    private Path insideRoot(Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        if (!normalized.startsWith(root)) {
            throw new StoragePathException("Resolved storage path escapes the storage root");
        }
        return normalized;
    }
}
