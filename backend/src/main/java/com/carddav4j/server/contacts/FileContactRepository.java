package com.carddav4j.server.contacts;

import com.carddav4j.server.storage.StoragePaths;
import com.carddav4j.server.storage.StorageRepositoryException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;

@Repository
public class FileContactRepository implements ContactRepository {

    private static final String VCARD_EXTENSION = ".vcf";

    private final StoragePaths storagePaths;
    private final ContactEtagService etagService;

    public FileContactRepository(StoragePaths storagePaths, ContactEtagService etagService) {
        this.storagePaths = storagePaths;
        this.etagService = etagService;
    }

    @Override
    public synchronized ContactResource save(String ownerUsername, String addressBookSlug, String contactId, String vcard) {
        String normalizedContactId = storagePaths.normalizeContactId(contactId);
        Path contactFile = storagePaths.contactFile(ownerUsername, addressBookSlug, normalizedContactId);

        try {
            Files.createDirectories(contactFile.getParent());
            Path temporaryFile = Files.createTempFile(contactFile.getParent(), normalizedContactId, ".vcf.tmp");
            Files.writeString(temporaryFile, normalizeVcard(vcard), StandardCharsets.UTF_8);
            Files.move(temporaryFile, contactFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return readContact(normalizedContactId, contactFile);
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to write contact file", exception);
        }
    }

    @Override
    public synchronized Optional<ContactResource> findById(String ownerUsername, String addressBookSlug, String contactId) {
        String normalizedContactId = storagePaths.normalizeContactId(contactId);
        Path contactFile = storagePaths.contactFile(ownerUsername, addressBookSlug, normalizedContactId);
        if (!Files.exists(contactFile)) {
            return Optional.empty();
        }
        return Optional.of(readContact(normalizedContactId, contactFile));
    }

    @Override
    public synchronized List<ContactResource> findAll(String ownerUsername, String addressBookSlug) {
        Path contactsRoot = storagePaths.contactsRoot(ownerUsername, addressBookSlug);
        if (!Files.exists(contactsRoot)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.list(contactsRoot)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(VCARD_EXTENSION))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .map(this::readContact)
                    .toList();
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to list contact files", exception);
        }
    }

    @Override
    public synchronized void delete(String ownerUsername, String addressBookSlug, String contactId) {
        Path contactFile = storagePaths.contactFile(ownerUsername, addressBookSlug, contactId);
        try {
            Files.deleteIfExists(contactFile);
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to delete contact file", exception);
        }
    }

    private ContactResource readContact(Path contactFile) {
        String filename = contactFile.getFileName().toString();
        String contactId = filename.substring(0, filename.length() - VCARD_EXTENSION.length());
        return readContact(contactId, contactFile);
    }

    private ContactResource readContact(String contactId, Path contactFile) {
        try {
            String vcard = Files.readString(contactFile, StandardCharsets.UTF_8);
            Instant lastModified = Files.getLastModifiedTime(contactFile).toInstant();
            return new ContactResource(contactId, vcard, etagService.etagFor(vcard), lastModified);
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to read contact file", exception);
        }
    }

    private String normalizeVcard(String vcard) {
        return vcard == null ? "" : vcard;
    }
}
