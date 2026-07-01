package com.carddav4j.server.carddav;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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
                                <D:propfind xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                                  <D:prop>
                                    <D:current-user-principal/>
                                    <C:addressbook-home-set/>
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
                                    <C:supported-address-data xmlns:C="urn:ietf:params:xml:ns:carddav"/>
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
    void propfindReturnsRequestedMetadataAndMissingPropertiesSeparately() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        createContact(username, slug, "Jane Smith");

        mockMvc.perform(request(HttpMethod.valueOf("PROPFIND"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .header("Depth", "0")
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:propfind xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav" xmlns:CS="http://calendarserver.org/ns/">
                                  <D:prop>
                                    <D:displayname/>
                                    <D:sync-token/>
                                    <D:supported-report-set/>
                                    <D:owner/>
                                    <C:max-resource-size/>
                                    <CS:getctag/>
                                  </D:prop>
                                </D:propfind>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("<D:displayname>Personal</D:displayname>")))
                .andExpect(content().string(containsString("<D:sync-token>carddav4j:")))
                .andExpect(content().string(containsString("<D:supported-report-set>")))
                .andExpect(content().string(containsString("<C:addressbook-query")))
                .andExpect(content().string(containsString("<C:addressbook-multiget")))
                .andExpect(content().string(containsString("<D:sync-collection")))
                .andExpect(content().string(containsString("<C:max-resource-size>10485760</C:max-resource-size>")))
                .andExpect(content().string(containsString("<CS:getctag>carddav4j:")))
                .andExpect(content().string(containsString("<D:owner/>")))
                .andExpect(content().string(containsString("HTTP/1.1 404 Not Found")))
                .andExpect(content().string(not(containsString("<C:supported-address-data>"))));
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

    @Test
    void reportAddressBookQueryReturnsContactVcards() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = createContact(username, slug, "Jane Smith");

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <C:addressbook-query xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                                  <D:prop>
                                    <D:getetag/>
                                    <C:address-data/>
                                  </D:prop>
                                </C:addressbook-query>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf</D:href>")))
                .andExpect(content().string(containsString("<D:getetag>")))
                .andExpect(content().string(containsString("<D:getcontenttype>text/vcard</D:getcontenttype>")))
                .andExpect(content().string(containsString("<C:address-data>")))
                .andExpect(content().string(containsString("FN:Jane Smith")));
    }

    @Test
    void reportAddressBookMultigetReturnsRequestedContactVcards() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String janeId = createContact(username, slug, "Jane Smith");
        createContact(username, slug, "Bob Jones");
        String missingId = UUID.randomUUID().toString();

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <C:addressbook-multiget xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                                  <D:prop>
                                    <D:getetag/>
                                    <C:address-data/>
                                  </D:prop>
                                  <D:href>/dav/%s/addressbooks/%s/%s.vcf</D:href>
                                  <D:href>/dav/%s/addressbooks/%s/%s.vcf</D:href>
                                </C:addressbook-multiget>
                                """.formatted(username, slug, janeId, username, slug, missingId)))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("FN:Jane Smith")))
                .andExpect(content().string(not(containsString("FN:Bob Jones"))))
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/" + slug + "/" + missingId + ".vcf</D:href>")))
                .andExpect(content().string(containsString("HTTP/1.1 404 Not Found")));
    }

    @Test
    void reportRejectsAnotherUsersDavPath() throws Exception {
        String username = createUser();
        String otherUsername = createUser();
        String otherSlug = createAddressBook(otherUsername);

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + otherUsername + "/addressbooks/" + otherSlug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <C:addressbook-query xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                                  <D:prop><C:address-data/></D:prop>
                                </C:addressbook-query>
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void reportSyncCollectionReturnsContactsThenCurrentTokenOnly() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = createContact(username, slug, "Jane Smith");

        MvcResult initialResult = mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:sync-collection xmlns:D="DAV:">
                                  <D:sync-token/>
                                  <D:sync-level>1</D:sync-level>
                                  <D:prop>
                                    <D:getetag/>
                                  </D:prop>
                                </D:sync-collection>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("<D:sync-token>carddav4j:")))
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf</D:href>")))
                .andExpect(content().string(containsString("FN:Jane Smith")))
                .andReturn();

        String syncToken = extractSyncToken(initialResult);

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:sync-collection xmlns:D="DAV:">
                                  <D:sync-token>%s</D:sync-token>
                                  <D:sync-level>1</D:sync-level>
                                  <D:prop>
                                    <D:getetag/>
                                  </D:prop>
                                </D:sync-collection>
                                """.formatted(syncToken)))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("<D:sync-token>" + syncToken + "</D:sync-token>")))
                .andExpect(content().string(not(containsString("FN:Jane Smith"))))
                .andExpect(content().string(not(containsString(contactId + ".vcf"))));
    }

    @Test
    void putCreatesAndReplacesContactResource() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = UUID.randomUUID().toString();

        mockMvc.perform(request(HttpMethod.PUT, "/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Smith")))
                .andExpect(status().isCreated());

        mockMvc.perform(request(HttpMethod.PUT, "/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Jones")))
                .andExpect(status().isNoContent());

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content(addressBookQueryXml()))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("FN:Jane Jones")))
                .andExpect(content().string(not(containsString("FN:Jane Smith"))));
    }

    @Test
    void deleteRemovesContactResource() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = UUID.randomUUID().toString();

        mockMvc.perform(request(HttpMethod.PUT, "/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Smith")))
                .andExpect(status().isCreated());

        mockMvc.perform(request(HttpMethod.DELETE, "/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(request(HttpMethod.valueOf("REPORT"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <C:addressbook-multiget xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                                  <D:prop><C:address-data/></D:prop>
                                  <D:href>/dav/%s/addressbooks/%s/%s.vcf</D:href>
                                </C:addressbook-multiget>
                                """.formatted(username, slug, contactId)))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("HTTP/1.1 404 Not Found")));
    }

    @Test
    void putHonorsIfNoneMatchForCreateOnlyRequests() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = UUID.randomUUID().toString();

        mockMvc.perform(request(HttpMethod.PUT, contactHref(username, slug, contactId))
                        .with(httpBasic(username, "password123"))
                        .header("If-None-Match", "*")
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Smith")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("ETag"));

        mockMvc.perform(request(HttpMethod.PUT, contactHref(username, slug, contactId))
                        .with(httpBasic(username, "password123"))
                        .header("If-None-Match", "*")
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Jones")))
                .andExpect(status().isPreconditionFailed());
    }

    @Test
    void putHonorsIfMatchForStaleUpdateProtection() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = UUID.randomUUID().toString();
        String href = contactHref(username, slug, contactId);

        MvcResult createResult = mockMvc.perform(request(HttpMethod.PUT, href)
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Smith")))
                .andExpect(status().isCreated())
                .andReturn();
        String etag = createResult.getResponse().getHeader("ETag");

        mockMvc.perform(request(HttpMethod.PUT, href)
                        .with(httpBasic(username, "password123"))
                        .header("If-Match", "\"stale\"")
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Stale")))
                .andExpect(status().isPreconditionFailed());

        mockMvc.perform(request(HttpMethod.PUT, href)
                        .with(httpBasic(username, "password123"))
                        .header("If-Match", etag)
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Jones")))
                .andExpect(status().isNoContent())
                .andExpect(header().exists("ETag"));
    }

    @Test
    void deleteHonorsIfMatchForStaleDeleteProtection() throws Exception {
        String username = createUser();
        String slug = createAddressBook(username);
        String contactId = UUID.randomUUID().toString();
        String href = contactHref(username, slug, contactId);

        MvcResult createResult = mockMvc.perform(request(HttpMethod.PUT, href)
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.parseMediaType("text/vcard"))
                        .content(vcard(contactId, "Jane Smith")))
                .andExpect(status().isCreated())
                .andReturn();
        String etag = createResult.getResponse().getHeader("ETag");

        mockMvc.perform(request(HttpMethod.DELETE, href)
                        .with(httpBasic(username, "password123"))
                        .header("If-Match", "\"stale\""))
                .andExpect(status().isPreconditionFailed());

        mockMvc.perform(request(HttpMethod.DELETE, href)
                        .with(httpBasic(username, "password123"))
                        .header("If-Match", etag))
                .andExpect(status().isNoContent());
    }

    @Test
    void mkcolCreatesAddressBookCollection() throws Exception {
        String username = createUser();
        String slug = "work-" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(request(HttpMethod.valueOf("MKCOL"), "/dav/" + username + "/addressbooks/" + slug + "/")
                        .with(httpBasic(username, "password123")))
                .andExpect(status().isCreated());

        mockMvc.perform(request(HttpMethod.valueOf("PROPFIND"), "/dav/" + username + "/addressbooks/")
                        .with(httpBasic(username, "password123"))
                        .header("Depth", "1")
                        .contentType(MediaType.APPLICATION_XML)
                        .content("""
                                <D:propfind xmlns:D="DAV:">
                                  <D:prop><D:displayname/></D:prop>
                                </D:propfind>
                                """))
                .andExpect(status().isMultiStatus())
                .andExpect(content().string(containsString("<D:href>/dav/" + username + "/addressbooks/" + slug + "/</D:href>")))
                .andExpect(content().string(containsString("<D:displayname>" + slug + "</D:displayname>")));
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

    private String createContact(String username, String slug, String fullName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/address-books/" + slug + "/contacts")
                        .with(httpBasic(username, "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "givenName": "%s",
                                  "familyName": "Smith",
                                  "emails": ["contact@example.com"],
                                  "phones": [],
                                  "organization": "Example Ltd",
                                  "notes": "CardDAV test"
                                }
                                """.formatted(fullName, fullName.split(" ")[0])))
                .andExpect(status().isOk())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private String addressBookQueryXml() {
        return """
                <C:addressbook-query xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:carddav">
                  <D:prop>
                    <D:getetag/>
                    <C:address-data/>
                  </D:prop>
                </C:addressbook-query>
                """;
    }

    private String vcard(String contactId, String fullName) {
        return """
                BEGIN:VCARD
                VERSION:3.0
                UID:%s
                FN:%s
                END:VCARD
                """.formatted(contactId, fullName);
    }

    private String contactHref(String username, String slug, String contactId) {
        return "/dav/" + username + "/addressbooks/" + slug + "/" + contactId + ".vcf";
    }

    private String extractSyncToken(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        var matcher = Pattern.compile("<D:sync-token>([^<]+)</D:sync-token>").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain a sync token: " + body);
        }
        return matcher.group(1);
    }
}
