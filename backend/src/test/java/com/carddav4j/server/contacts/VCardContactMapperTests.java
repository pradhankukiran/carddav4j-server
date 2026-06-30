package com.carddav4j.server.contacts;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class VCardContactMapperTests {

    private static final String CONTACT_ID = "018f7a3e-6d0d-7b51-9d47-527a0d7f1f21";

    private final VCardContactMapper mapper = new VCardContactMapper();

    @Test
    void mapsContactFieldsToVcardText() {
        String vcard = mapper.toVcard(CONTACT_ID, janeSmith());

        assertThat(vcard).contains("BEGIN:VCARD");
        assertThat(vcard).contains("VERSION:3.0");
        assertThat(vcard).contains("UID:" + CONTACT_ID);
        assertThat(vcard).contains("FN:Jane Smith");
        assertThat(vcard).contains("N:Smith;Jane");
        assertThat(vcard).contains("EMAIL:jane@example.com");
        assertThat(vcard).contains("TEL:+15550101010");
        assertThat(vcard).contains("ORG:Example Ltd");
        assertThat(vcard).contains("NOTE:Met at conference");
    }

    @Test
    void mapsVcardTextToContactResponse() {
        String vcard = mapper.toVcard(CONTACT_ID, janeSmith());

        ContactResponse response = mapper.toResponse(CONTACT_ID, vcard, "\"abc123\"");

        assertThat(response.id()).isEqualTo(CONTACT_ID);
        assertThat(response.fullName()).isEqualTo("Jane Smith");
        assertThat(response.givenName()).isEqualTo("Jane");
        assertThat(response.familyName()).isEqualTo("Smith");
        assertThat(response.emails()).containsExactly("jane@example.com");
        assertThat(response.phones()).containsExactly("+15550101010");
        assertThat(response.organization()).isEqualTo("Example Ltd");
        assertThat(response.notes()).isEqualTo("Met at conference");
        assertThat(response.etag()).isEqualTo("\"abc123\"");
    }

    @Test
    void parsesMultipleImportedVcards() {
        String importText = mapper.toVcard(CONTACT_ID, janeSmith())
                + mapper.toVcard("018f7a40-1835-72ff-8ea9-b472c52468ce", bobJones());

        assertThat(mapper.parseAll(importText)).hasSize(2);
    }

    private ContactFields janeSmith() {
        return new ContactFields(
                "Jane Smith",
                "Jane",
                "Smith",
                List.of("jane@example.com"),
                List.of("+15550101010"),
                "Example Ltd",
                "Met at conference"
        );
    }

    private ContactFields bobJones() {
        return new ContactFields(
                "Bob Jones",
                "Bob",
                "Jones",
                List.of("bob@example.com"),
                List.of(),
                null,
                null
        );
    }
}
