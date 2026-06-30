package com.carddav4j.server.addressbook;

import com.carddav4j.server.storage.StoragePaths;
import com.carddav4j.server.storage.StorageRepositoryException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

@Repository
public class FileAddressBookRepository implements AddressBookRepository {

    private final ObjectMapper objectMapper;
    private final StoragePaths storagePaths;

    public FileAddressBookRepository(ObjectMapper objectMapper, StoragePaths storagePaths) {
        this.objectMapper = objectMapper;
        this.storagePaths = storagePaths;
    }

    @Override
    public synchronized AddressBookMetadata save(AddressBookMetadata metadata) {
        AddressBookMetadata normalizedMetadata = normalizeMetadata(metadata);
        Path metadataFile = storagePaths.addressBookMetadataFile(
                normalizedMetadata.ownerUsername(),
                normalizedMetadata.slug()
        );

        try {
            Files.createDirectories(metadataFile.getParent());
            Files.createDirectories(storagePaths.contactsRoot(
                    normalizedMetadata.ownerUsername(),
                    normalizedMetadata.slug()
            ));
            Path temporaryFile = Files.createTempFile(metadataFile.getParent(), "addressbook", ".json.tmp");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporaryFile.toFile(), normalizedMetadata);
            Files.move(temporaryFile, metadataFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return normalizedMetadata;
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to write address book metadata", exception);
        }
    }

    @Override
    public synchronized Optional<AddressBookMetadata> findBySlug(String ownerUsername, String slug) {
        Path metadataFile = storagePaths.addressBookMetadataFile(ownerUsername, slug);
        if (!Files.exists(metadataFile)) {
            return Optional.empty();
        }
        return Optional.of(readMetadata(metadataFile));
    }

    @Override
    public synchronized List<AddressBookMetadata> findAllByOwner(String ownerUsername) {
        Path addressBooksRoot = storagePaths.addressBooksRoot(ownerUsername);
        if (!Files.exists(addressBooksRoot)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.list(addressBooksRoot)) {
            return paths
                    .map(path -> path.resolve("addressbook.json"))
                    .filter(Files::isRegularFile)
                    .map(this::readMetadata)
                    .sorted(Comparator.comparing(AddressBookMetadata::slug))
                    .toList();
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to list address books", exception);
        }
    }

    @Override
    public synchronized void delete(String ownerUsername, String slug) {
        Path addressBookRoot = storagePaths.addressBookRoot(ownerUsername, slug);
        if (!Files.exists(addressBookRoot)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(addressBookRoot)) {
            List<Path> pathsToDelete = paths
                    .sorted(Comparator.reverseOrder())
                    .toList();
            for (Path path : pathsToDelete) {
                Files.deleteIfExists(path);
            }
        } catch (IOException exception) {
            throw new StorageRepositoryException("Failed to delete address book", exception);
        }
    }

    private AddressBookMetadata readMetadata(Path metadataFile) {
        try {
            return objectMapper.readValue(metadataFile.toFile(), AddressBookMetadata.class);
        } catch (RuntimeException exception) {
            throw new StorageRepositoryException("Failed to read address book metadata", exception);
        }
    }

    private AddressBookMetadata normalizeMetadata(AddressBookMetadata metadata) {
        String ownerUsername = storagePaths.normalizeUsername(metadata.ownerUsername());
        String slug = storagePaths.normalizeSlug(metadata.slug());
        String id = metadata.id() == null || metadata.id().isBlank()
                ? slug
                : storagePaths.normalizeSlug(metadata.id());

        return new AddressBookMetadata(
                id,
                slug,
                metadata.displayName(),
                metadata.description(),
                ownerUsername,
                metadata.createdAt(),
                metadata.updatedAt(),
                metadata.shares()
        );
    }
}
