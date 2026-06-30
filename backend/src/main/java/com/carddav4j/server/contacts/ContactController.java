package com.carddav4j.server.contacts;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/address-books/{bookId}/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public ResponseEntity<List<ContactResponse>> list(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(contactService.list(userDetails.getUsername(), bookId, q));
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @Valid @RequestBody ContactFields request
    ) {
        return ResponseEntity.ok(contactService.create(userDetails.getUsername(), bookId, request));
    }

    @GetMapping("/{contactId}")
    public ResponseEntity<ContactResponse> get(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @PathVariable String contactId
    ) {
        return ResponseEntity.ok(contactService.get(userDetails.getUsername(), bookId, contactId));
    }

    @PatchMapping("/{contactId}")
    public ResponseEntity<ContactResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @PathVariable String contactId,
            @Valid @RequestBody ContactFields request
    ) {
        return ResponseEntity.ok(contactService.update(userDetails.getUsername(), bookId, contactId, request));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @PathVariable String contactId
    ) {
        contactService.delete(userDetails.getUsername(), bookId, contactId);
        return ResponseEntity.noContent().build();
    }
}
