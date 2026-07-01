package com.carddav4j.server.carddav;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.storage-path=target/test-data/carddav-controller",
        "app.public-base-url=https://backend.example.test",
        "app.seed-users=false"
})
@AutoConfigureMockMvc
class CardDavControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void optionsReturnsDavCapabilities() throws Exception {
        String username = createUser();

        mockMvc.perform(options("/dav/" + username + "/")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNoContent())
                .andExpect(header().string("DAV", containsString("addressbook")))
                .andExpect(header().string("Allow", containsString("PROPFIND")))
                .andExpect(header().string("Allow", containsString("REPORT")))
                .andExpect(header().string("Allow", containsString("PUT")))
                .andExpect(header().string("Allow", containsString("DELETE")));
    }

    @Test
    void davRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(options("/dav/alice/"))
                .andExpect(status().isUnauthorized());
    }

    private String createUser() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "displayName": "CardDAV User",
                                  "password": "password123"
                                }
                                """.formatted(username)))
                .andExpect(status().isOk());
        return username;
    }
}
