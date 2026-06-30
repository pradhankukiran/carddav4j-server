package com.carddav4j.server.contacts;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ContactEtagServiceTests {

    private final ContactEtagService etagService = new ContactEtagService();

    @Test
    void createsQuotedStableEtagForSameVcardContent() {
        String vcard = """
                BEGIN:VCARD
                VERSION:3.0
                FN:Jane Smith
                END:VCARD
                """;

        String firstEtag = etagService.etagFor(vcard);
        String secondEtag = etagService.etagFor(vcard);

        assertThat(firstEtag).isEqualTo(secondEtag);
        assertThat(firstEtag).startsWith("\"").endsWith("\"");
    }

    @Test
    void changesEtagWhenVcardContentChanges() {
        assertThat(etagService.etagFor("FN:Jane Smith"))
                .isNotEqualTo(etagService.etagFor("FN:Jane Jones"));
    }
}
