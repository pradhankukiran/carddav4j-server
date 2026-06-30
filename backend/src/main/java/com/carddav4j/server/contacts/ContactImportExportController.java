package com.carddav4j.server.contacts;

import java.io.IOException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/address-books/{bookId}")
public class ContactImportExportController {

    private static final MediaType TEXT_VCARD = MediaType.parseMediaType("text/vcard");

    private final ContactService contactService;

    public ContactImportExportController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ContactImportResult> importContacts(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        String vcardText = new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok(contactService.importContacts(userDetails.getUsername(), bookId, vcardText));
    }

    @GetMapping(value = "/export", produces = "text/vcard")
    public ResponseEntity<String> exportContacts(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId
    ) {
        String vcardText = contactService.exportContacts(userDetails.getUsername(), bookId);
        return ResponseEntity.ok()
                .contentType(TEXT_VCARD)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(bookId + ".vcf")
                        .build()
                        .toString())
                .body(vcardText);
    }
}
