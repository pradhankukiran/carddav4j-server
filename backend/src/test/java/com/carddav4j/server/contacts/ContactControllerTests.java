package com.carddav4j.server.contacts;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "app.storage-path=target/test-data/contact-controller",
        "app.public-base-url=https://backend.example.test",
        "app.seed-users=false"
})
@AutoConfigureMockMvc
class ContactControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsListsSearchesGetsUpdatesAndDeletesContact() throws Exception {
        String username = createUser();
        String bookId = createAddressBook(username);

        MvcResult createResult = mockMvc.perform(post("/api/address-books/" + bookId + "/contacts")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(janeSmithJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", matchesPattern("[0-9a-f-]{36}")))
                .andExpect(jsonPath("$.fullName", equalTo("Jane Smith")))
                .andExpect(jsonPath("$.givenName", equalTo("Jane")))
                .andExpect(jsonPath("$.familyName", equalTo("Smith")))
                .andExpect(jsonPath("$.emails[0]", equalTo("jane@example.com")))
                .andExpect(jsonPath("$.phones[0]", equalTo("+15550101010")))
                .andExpect(jsonPath("$.organization", equalTo("Example Ltd")))
                .andExpect(jsonPath("$.etag", matchesPattern("\"[0-9a-f]+\"")))
                .andReturn();

        String contactId = JsonPathValue.read(createResult, "$.id");

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", equalTo(contactId)));

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts?q=jane")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", equalTo(contactId)));

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts?q=missing")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", equalTo(0)));

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts/" + contactId)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", equalTo("Jane Smith")));

        mockMvc.perform(patch("/api/address-books/" + bookId + "/contacts/" + contactId)
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Jane Jones",
                                  "givenName": "Jane",
                                  "familyName": "Jones",
                                  "emails": ["jane.jones@example.com"],
                                  "phones": ["+15550101011"],
                                  "organization": "Updated Ltd",
                                  "notes": "Updated note"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(contactId)))
                .andExpect(jsonPath("$.fullName", equalTo("Jane Jones")))
                .andExpect(jsonPath("$.emails[0]", equalTo("jane.jones@example.com")));

        mockMvc.perform(get("/api/address-books/" + bookId)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactCount", equalTo(1)));

        mockMvc.perform(delete("/api/address-books/" + bookId + "/contacts/" + contactId)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/address-books/" + bookId + "/contacts/" + contactId)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", equalTo("CONTACT_NOT_FOUND")));
    }

    @Test
    void rejectsContactInMissingAddressBook() throws Exception {
        String username = createUser();

        mockMvc.perform(post("/api/address-books/missing-book/contacts")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(janeSmithJson()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", equalTo("ADDRESS_BOOK_NOT_FOUND")));
    }

    @Test
    void validatesFullName() throws Exception {
        String username = createUser();
        String bookId = createAddressBook(username);

        mockMvc.perform(post("/api/address-books/" + bookId + "/contacts")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", equalTo("VALIDATION_FAILED")));
    }

    private String createUser() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "displayName": "Contact User",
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

    private String janeSmithJson() {
        return """
                {
                  "fullName": "Jane Smith",
                  "givenName": "Jane",
                  "familyName": "Smith",
                  "emails": ["jane@example.com"],
                  "phones": ["+15550101010"],
                  "organization": "Example Ltd",
                  "notes": "Met at conference"
                }
                """;
    }

    private static class JsonPathValue {
        static String read(MvcResult result, String expression) throws Exception {
            return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), expression);
        }
    }
}
