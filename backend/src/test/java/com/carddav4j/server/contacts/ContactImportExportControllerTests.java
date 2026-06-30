package com.carddav4j.server.contacts;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.storage-path=target/test-data/contact-import-export-controller",
        "app.seed-users=false"
})
@AutoConfigureMockMvc
class ContactImportExportControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void importsAndExportsVcards() throws Exception {
        String username = createUser();
        String bookId = createAddressBook(username);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "contacts.vcf",
                "text/vcard",
                importText().getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/address-books/" + bookId + "/import")
                        .file(file)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported", equalTo(2)))
                .andExpect(jsonPath("$.skipped", equalTo(0)))
                .andExpect(jsonPath("$.errors.length()", equalTo(0)));

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", equalTo(2)));

        mockMvc.perform(get("/api/address-books/" + bookId + "/export")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/vcard"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(bookId + ".vcf")))
                .andExpect(content().string(containsString("FN:Jane Smith")))
                .andExpect(content().string(containsString("FN:Bob Jones")));
    }

    @Test
    void skipsImportedVcardWithoutFullName() throws Exception {
        String username = createUser();
        String bookId = createAddressBook(username);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "contacts.vcf",
                "text/vcard",
                """
                        BEGIN:VCARD
                        VERSION:3.0
                        UID:018f7a3e-6d0d-7b51-9d47-527a0d7f1f21
                        EMAIL:missing-name@example.com
                        END:VCARD
                        """.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/address-books/" + bookId + "/import")
                        .file(file)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported", equalTo(0)))
                .andExpect(jsonPath("$.skipped", equalTo(1)))
                .andExpect(jsonPath("$.errors[0]", containsString("missing fullName")));
    }

    private String createUser() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "displayName": "Import User",
                                  "password": "password123"
                                }
                                """.formatted(username)))
                .andExpect(status().isOk());
        return username;
    }

    private String createAddressBook(String username) throws Exception {
        String slug = "personal-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/address-books")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "%s",
                                  "displayName": "Personal"
                                }
                                """.formatted(slug)))
                .andExpect(status().isOk());
        return slug;
    }

    private String importText() {
        return """
                BEGIN:VCARD
                VERSION:3.0
                UID:018f7a3e-6d0d-7b51-9d47-527a0d7f1f21
                FN:Jane Smith
                N:Smith;Jane;;;
                EMAIL:jane@example.com
                END:VCARD
                BEGIN:VCARD
                VERSION:3.0
                UID:018f7a40-1835-72ff-8ea9-b472c52468ce
                FN:Bob Jones
                N:Jones;Bob;;;
                EMAIL:bob@example.com
                END:VCARD
                """;
    }
}
