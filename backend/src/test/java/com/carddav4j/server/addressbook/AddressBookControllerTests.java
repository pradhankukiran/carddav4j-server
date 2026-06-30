package com.carddav4j.server.addressbook;

import static org.hamcrest.Matchers.equalTo;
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

@SpringBootTest(properties = {
        "app.storage-path=target/test-data/address-book-controller",
        "app.public-base-url=https://backend.example.test",
        "app.seed-users=false"
})
@AutoConfigureMockMvc
class AddressBookControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsListsGetsUpdatesAndDeletesAddressBook() throws Exception {
        String username = createUser();
        String slug = "personal-" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(post("/api/address-books")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "%s",
                                  "displayName": "Personal",
                                  "description": "Personal contacts"
                                }
                                """.formatted(slug)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(slug)))
                .andExpect(jsonPath("$.slug", equalTo(slug)))
                .andExpect(jsonPath("$.displayName", equalTo("Personal")))
                .andExpect(jsonPath("$.description", equalTo("Personal contacts")))
                .andExpect(jsonPath("$.contactCount", equalTo(0)))
                .andExpect(jsonPath("$.carddavUrl", equalTo("https://backend.example.test/dav/" + username + "/addressbooks/" + slug + "/")));

        mockMvc.perform(get("/api/address-books")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug", equalTo(slug)));

        mockMvc.perform(get("/api/address-books/" + slug)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug", equalTo(slug)));

        mockMvc.perform(patch("/api/address-books/" + slug)
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "Personal Updated",
                                  "description": "Updated contacts"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", equalTo("Personal Updated")))
                .andExpect(jsonPath("$.description", equalTo("Updated contacts")));

        mockMvc.perform(delete("/api/address-books/" + slug)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/address-books/" + slug)
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", equalTo("ADDRESS_BOOK_NOT_FOUND")));
    }

    @Test
    void rejectsDuplicateAddressBookSlugForSameUser() throws Exception {
        String username = createUser();
        String slug = "work-" + UUID.randomUUID().toString().substring(0, 8);
        String body = """
                {
                  "slug": "%s",
                  "displayName": "Work"
                }
                """.formatted(slug);

        mockMvc.perform(post("/api/address-books")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/address-books")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", equalTo("ADDRESS_BOOK_ALREADY_EXISTS")));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/address-books"))
                .andExpect(status().isUnauthorized());
    }

    private String createUser() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "displayName": "Address Book User",
                                  "password": "password123"
                                }
                                """.formatted(username)))
                .andExpect(status().isOk());
        return username;
    }
}
