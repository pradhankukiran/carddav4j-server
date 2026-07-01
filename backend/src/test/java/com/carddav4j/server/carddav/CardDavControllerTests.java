package com.carddav4j.server.carddav;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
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

    @Test
    void propfindReturnsPrincipalDiscoveryProperties() throws Exception {
        String username = createUser();

        mockMvc.perform(request(HttpMethod.valueOf("PROPFIND"), "/dav/" + username + "/")
                        .with(httpBasic(username, "password123"))
                        .header("Depth", "0")
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:propfind xmlns:D="DAV:">
                                  <D:prop>
                                    <D:current-user-principal/>
                                  </D:prop>
                                </D:propfind>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(header().string("DAV", containsString("addressbook")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/</D:href>")))
                .andExpect(content().string(containsString("<D:current-user-principal>")))
                .andExpect(content().string(containsString("<C:addressbook-home-set>")))
                .andExpect(content().string(containsString("/dav/" + username + "/addressbooks/")));
    }

    @Test
    void propfindReturnsAddressBookCollectionsAtDepthOne() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);

        mockMvc.perform(request(HttpMethod.valueOf("PROPFIND"), "/dav/" + username + "/addressbooks/")
                        .with(httpBasic(username, "password123"))
                        .header("Depth", "1")
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:propfind xmlns:D="DAV:">
                                  <D:prop>
                                    <D:displayname/>
                                    <D:resourcetype/>
                                  </D:prop>
                                </D:propfind>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/</D:href>")))
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/" + slug + "/</D:href>")))
                .andExpect(content().string(containsString("<D:displayname>Personal</D:displayname>")))
                .andExpect(content().string(containsString("<C:addressbook")))
                .andExpect(content().string(containsString("<C:supported-address-data>")));
    }

    @Test
    void propfindRejectsAnotherUsersDavPath() throws Exception {
        String username = createUser();
        createUser();

        mockMvc.perform(request(HttpMethod.valueOf("PROPFIND"), "/dav/someone-else/")
                        .with(httpBasic(username, "password123"))
                        .header("Depth", "0"))
                .andExpect(status().isForbidden());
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
}
