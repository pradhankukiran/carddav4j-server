package com.carddav4j.server.contacts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.carddav4j.server.config.AppProperties;
import com.carddav4j.server.storage.StoragePathException;
import com.carddav4j.server.storage.StoragePaths;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileContactRepositoryTests {

    private static final String CONTACT_ID = "018f7a3e-6d0d-7b51-9d47-527a0d7f1f21";
    private static final String SECOND_CONTACT_ID = "018f7a40-1835-72ff-8ea9-b472c52468ce";

    @TempDir
    private Path storageRoot;

    private StoragePaths storagePaths;
    private FileContactRepository repository;

    @BeforeEach
    void setUp() {
        storagePaths = new StoragePaths(new AppProperties(
                "http://localhost:8080",
                "http://localhost:3000",
                storageRoot.toString(),
                false
        ));
        repository = new FileContactRepository(storagePaths, new ContactEtagService());
    }

    @Test
    void savesAndReadsVcardFile() {
        ContactResource savedContact = repository.save("alice", "personal", CONTACT_ID, janeSmithVcard());

        assertThat(repository.findById("alice", "personal", CONTACT_ID))
                .contains(savedContact);
        assertThat(Files.exists(storagePaths.contactFile("alice", "personal", CONTACT_ID))).isTrue();
        assertThat(savedContact.vcard()).contains("FN:Jane Smith");
        assertThat(savedContact.etag()).startsWith("\"").endsWith("\"");
        assertThat(savedContact.lastModified()).isNotNull();
    }

    @Test
    void updatesExistingContactAndEtag() {
        ContactResource first = repository.save("alice", "personal", CONTACT_ID, janeSmithVcard());

        ContactResource updated = repository.save("alice", "personal", CONTACT_ID, janeJonesVcard());

        assertThat(updated.vcard()).contains("FN:Jane Jones");
        assertThat(updated.etag()).isNotEqualTo(first.etag());
        assertThat(repository.findAll("alice", "personal")).hasSize(1);
    }

    @Test
    void listsContactsByFilename() {
        repository.save("alice", "personal", SECOND_CONTACT_ID, janeJonesVcard());
        repository.save("alice", "personal", CONTACT_ID, janeSmithVcard());

        assertThat(repository.findAll("alice", "personal"))
                .extracting(ContactResource::id)
                .containsExactly(CONTACT_ID, SECOND_CONTACT_ID);
    }

    @Test
    void deletesContactFile() {
        repository.save("alice", "personal", CONTACT_ID, janeSmithVcard());

        repository.delete("alice", "personal", CONTACT_ID);

        assertThat(repository.findById("alice", "personal", CONTACT_ID)).isEmpty();
        assertThat(Files.exists(storagePaths.contactFile("alice", "personal", CONTACT_ID))).isFalse();
    }

    @Test
    void rejectsUnsafeContactId() {
        assertThatThrownBy(() -> repository.save("alice", "personal", "../jane", janeSmithVcard()))
                .isInstanceOf(StoragePathException.class);
    }

    private String janeSmithVcard() {
        return """
                BEGIN:VCARD
                VERSION:3.0
                UID:%s
                FN:Jane Smith
                END:VCARD
                """.formatted(CONTACT_ID);
    }

    private String janeJonesVcard() {
        return """
                BEGIN:VCARD
                VERSION:3.0
                UID:%s
                FN:Jane Jones
                END:VCARD
                """.formatted(CONTACT_ID);
    }
}
