package com.carddav4j.server.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.carddav4j.server.config.AppProperties;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StoragePathsTests {

    @TempDir
    private Path storageRoot;

    @Test
    void resolvesAddressBookAndContactPathsUnderStorageRoot() {
        StoragePaths paths = storagePaths();

        Path metadataFile = paths.addressBookMetadataFile("alice", "personal");
        Path contactFile = paths.contactFile("alice", "personal", "018f7a3e-6d0d-7b51-9d47-527a0d7f1f21");

        assertThat(metadataFile)
                .isEqualTo(storageRoot.toAbsolutePath().normalize()
                        .resolve("users/alice/addressbooks/personal/addressbook.json"));
        assertThat(contactFile)
                .isEqualTo(storageRoot.toAbsolutePath().normalize()
                        .resolve("users/alice/addressbooks/personal/contacts/018f7a3e-6d0d-7b51-9d47-527a0d7f1f21.vcf"));
    }

    @Test
    void rejectsUnsafeUsername() {
        StoragePaths paths = storagePaths();

        assertThatThrownBy(() -> paths.userRoot("../alice"))
                .isInstanceOf(StoragePathException.class)
                .hasMessageContaining("Username");
    }

    @Test
    void rejectsUnsafeAddressBookSlug() {
        StoragePaths paths = storagePaths();

        assertThatThrownBy(() -> paths.addressBookRoot("alice", "../personal"))
                .isInstanceOf(StoragePathException.class)
                .hasMessageContaining("slug");
    }

    @Test
    void rejectsNonUuidContactId() {
        StoragePaths paths = storagePaths();

        assertThatThrownBy(() -> paths.contactFile("alice", "personal", "../../contact"))
                .isInstanceOf(StoragePathException.class)
                .hasMessageContaining("UUID");
    }

    private StoragePaths storagePaths() {
        return new StoragePaths(new AppProperties(
                "http://localhost:8080",
                "http://localhost:3000",
                storageRoot.toString(),
                false
        ));
    }
}
