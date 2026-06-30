package com.carddav4j.server.addressbook;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/address-books")
public class AddressBookController {

    private final AddressBookService addressBookService;

    public AddressBookController(AddressBookService addressBookService) {
        this.addressBookService = addressBookService;
    }

    @GetMapping
    public ResponseEntity<List<AddressBookResponse>> list(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(addressBookService.list(userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<AddressBookResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateAddressBookRequest request
    ) {
        return ResponseEntity.ok(addressBookService.create(
                userDetails.getUsername(),
                request.slug(),
                request.displayName(),
                request.description()
        ));
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<AddressBookResponse> get(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId
    ) {
        return ResponseEntity.ok(addressBookService.get(userDetails.getUsername(), bookId));
    }

    @PatchMapping("/{bookId}")
    public ResponseEntity<AddressBookResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId,
            @Valid @RequestBody UpdateAddressBookRequest request
    ) {
        return ResponseEntity.ok(addressBookService.update(
                userDetails.getUsername(),
                bookId,
                request.displayName(),
                request.description()
        ));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String bookId
    ) {
        addressBookService.delete(userDetails.getUsername(), bookId);
        return ResponseEntity.noContent().build();
    }

    public record CreateAddressBookRequest(
            String slug,
            @NotBlank String displayName,
            String description
    ) {
    }

    public record UpdateAddressBookRequest(
            String displayName,
            String description
    ) {
    }
}
