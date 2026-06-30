package com.carddav4j.server.addressbook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.carddav4j.server.config.AppProperties;
import com.carddav4j.server.storage.StoragePathException;
import com.carddav4j.server.storage.StoragePaths;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = "app.seed-users=false")
class FileAddressBookRepositoryTests {

    @TempDir
    private Path storageRoot;

    @Autowired
    private ObjectMapper objectMapper;

    private StoragePaths storagePaths;
    private FileAddressBookRepository repository;

    @BeforeEach
    void setUp() {
        storagePaths = new StoragePaths(new AppProperties(
                "http://localhost:8080",
                "http://localhost:3000",
                storageRoot.toString(),
                false
        ));
        repository = new FileAddressBookRepository(objectMapper, storagePaths);
    }

    @Test
    void savesAndReadsAddressBookMetadata() {
        AddressBookMetadata metadata = personalAddressBook("personal", "Personal");

        repository.save(metadata);

        assertThat(repository.findBySlug("alice", "personal"))
                .contains(metadata);
        assertThat(Files.exists(storagePaths.addressBookMetadataFile("alice", "personal"))).isTrue();
        assertThat(Files.isDirectory(storagePaths.contactsRoot("alice", "personal"))).isTrue();
    }

    @Test
    void listsAddressBooksBySlug() {
        repository.save(personalAddressBook("work", "Work"));
        repository.save(personalAddressBook("personal", "Personal"));

        assertThat(repository.findAllByOwner("alice"))
                .extracting(AddressBookMetadata::slug)
                .containsExactly("personal", "work");
    }

    @Test
    void deletesAddressBookDirectory() {
        repository.save(personalAddressBook("personal", "Personal"));

        repository.delete("alice", "personal");

        assertThat(repository.findBySlug("alice", "personal")).isEmpty();
        assertThat(Files.exists(storagePaths.addressBookRoot("alice", "personal"))).isFalse();
    }

    @Test
    void rejectsUnsafeMetadataSlug() {
        AddressBookMetadata metadata = personalAddressBook("../personal", "Personal");

        assertThatThrownBy(() -> repository.save(metadata))
                .isInstanceOf(StoragePathException.class);
    }

    private AddressBookMetadata personalAddressBook(String slug, String displayName) {
        Instant now = Instant.parse("2026-06-30T00:00:00Z");
        return new AddressBookMetadata(
                slug,
                slug,
                displayName,
                "Personal contacts",
                "alice",
                now,
                now,
                List.of(new AddressBookShare("bob", AddressBookSharePermission.READ))
        );
    }
}
