package com.carddav4j.server.carddav;

import com.carddav4j.server.addressbook.AddressBookResponse;
import com.carddav4j.server.addressbook.AddressBookService;
import com.carddav4j.server.contacts.ContactRepository;
import com.carddav4j.server.contacts.ContactResource;
import com.carddav4j.server.contacts.VCardContactMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardDavController {

    private static final String DAV_CAPABILITIES = "1, 3, addressbook";
    private static final String ALLOWED_METHODS = "OPTIONS, PROPFIND, REPORT, PUT, DELETE, MKCOL";

    private final AddressBookService addressBookService;
    private final ContactRepository contactRepository;
    private final VCardContactMapper contactMapper;
    private final CardDavXmlResponseBuilder xmlResponseBuilder;

    public CardDavController(
            AddressBookService addressBookService,
            ContactRepository contactRepository,
            VCardContactMapper contactMapper,
            CardDavXmlResponseBuilder xmlResponseBuilder
    ) {
        this.addressBookService = addressBookService;
        this.contactRepository = contactRepository;
        this.contactMapper = contactMapper;
        this.xmlResponseBuilder = xmlResponseBuilder;
    }

    @RequestMapping(path = "/dav/**", method = RequestMethod.OPTIONS)
    public ResponseEntity<String> options(HttpServletRequest request, Principal principal) {
        return ResponseEntity.noContent()
                .headers(davHeaders())
                .build();
    }

    @RequestMapping("/dav/**")
    public ResponseEntity<String> handle(HttpServletRequest request, Principal principal) {
        if ("PROPFIND".equals(request.getMethod())) {
            return propfind(request, principal);
        }
        if ("REPORT".equals(request.getMethod())) {
            return report(request, principal);
        }
        if ("PUT".equals(request.getMethod())) {
            return put(request, principal);
        }
        if ("DELETE".equals(request.getMethod())) {
            return delete(request, principal);
        }
        if ("MKCOL".equals(request.getMethod())) {
            return mkcol(request, principal);
        }

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(davHeaders())
                .body("");
    }

    private ResponseEntity<String> propfind(HttpServletRequest request, Principal principal) {
        CardDavPath path = CardDavPath.parse(request.getRequestURI());
        if (!principal.getName().equals(path.username())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(davHeaders())
                    .body("");
        }
        CardDavPropfindRequest propfindRequest = CardDavPropfindRequest.parse(request);

        String body;
        if (path.isPrincipal()) {
            body = xmlResponseBuilder.principal(path.username(), propfindRequest);
        } else if (path.isAddressBooksHome()) {
            List<AddressBookResponse> addressBooks = addressBookService.list(path.username());
            body = xmlResponseBuilder.addressBooks(
                    path.username(),
                    addressBooks,
                    "1".equals(depth(request)),
                    propfindRequest
            );
        } else if (path.isAddressBookCollection()) {
            AddressBookResponse addressBook = addressBookService.get(path.username(), path.addressBookSlug());
            List<ContactResource> contacts = contactRepository.findAll(path.username(), path.addressBookSlug());
            body = xmlResponseBuilder.addressBook(path.username(), addressBook, contacts, propfindRequest);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(davHeaders())
                    .body("");
        }

        return ResponseEntity.status(HttpStatus.MULTI_STATUS)
                .headers(davHeaders())
                .contentType(MediaType.parseMediaType("application/xml;charset=UTF-8"))
                .body(body);
    }

    private ResponseEntity<String> report(HttpServletRequest request, Principal principal) {
        CardDavPath path = CardDavPath.parse(request.getRequestURI());
        if (!principal.getName().equals(path.username())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(davHeaders())
                    .body("");
        }
        if (!path.isAddressBookCollection()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(davHeaders())
                    .body("");
        }

        addressBookService.getMetadata(path.username(), path.addressBookSlug());
        CardDavReportRequest reportRequest = CardDavReportRequest.parse(request);
        List<CardDavContactReportItem> items;

        if (reportRequest.isAddressBookQuery()) {
            items = contactRepository.findAll(path.username(), path.addressBookSlug()).stream()
                    .map(contact -> CardDavContactReportItem.found(
                            CardDavXmlResponseBuilder.contactHref(path.username(), path.addressBookSlug(), contact.id()),
                            contact))
                    .toList();
        } else if (reportRequest.isAddressBookMultiget()) {
            items = reportRequest.hrefs().stream()
                    .map(href -> contactForHref(path, href))
                    .toList();
        } else if (reportRequest.isSyncCollection()) {
            AddressBookResponse addressBook = addressBookService.get(path.username(), path.addressBookSlug());
            List<ContactResource> contacts = contactRepository.findAll(path.username(), path.addressBookSlug());
            String currentSyncToken = xmlResponseBuilder.collectionSyncToken(addressBook, contacts);
            items = currentSyncToken.equals(reportRequest.syncToken())
                    ? List.of()
                    : contacts.stream()
                            .map(contact -> CardDavContactReportItem.found(
                                    CardDavXmlResponseBuilder.contactHref(path.username(), path.addressBookSlug(), contact.id()),
                                    contact))
                            .toList();
            return ResponseEntity.status(HttpStatus.MULTI_STATUS)
                    .headers(davHeaders())
                    .contentType(MediaType.parseMediaType("application/xml;charset=UTF-8"))
                    .body(xmlResponseBuilder.syncCollection(items, currentSyncToken));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .headers(davHeaders())
                    .body("");
        }

        return ResponseEntity.status(HttpStatus.MULTI_STATUS)
                .headers(davHeaders())
                .contentType(MediaType.parseMediaType("application/xml;charset=UTF-8"))
                .body(xmlResponseBuilder.contacts(items));
    }

    private ResponseEntity<String> put(HttpServletRequest request, Principal principal) {
        CardDavPath path = CardDavPath.parse(request.getRequestURI());
        ResponseEntity<String> rejected = rejectNonOwnedContactPath(path, principal);
        if (rejected != null) {
            return rejected;
        }

        addressBookService.getMetadata(path.username(), path.addressBookSlug());
        ContactResource existing = contactRepository.findById(path.username(), path.addressBookSlug(), path.contactId())
                .orElse(null);
        ResponseEntity<String> preconditionFailure = rejectFailedPreconditions(request, existing);
        if (preconditionFailure != null) {
            return preconditionFailure;
        }

        String vcard = contactMapper.ensureSingleUidAndWrite(readBody(request), path.contactId());
        ContactResource saved = contactRepository.save(path.username(), path.addressBookSlug(), path.contactId(), vcard);

        return ResponseEntity.status(existing == null ? HttpStatus.CREATED : HttpStatus.NO_CONTENT)
                .headers(davHeaders())
                .eTag(saved.etag())
                .build();
    }

    private ResponseEntity<String> delete(HttpServletRequest request, Principal principal) {
        CardDavPath path = CardDavPath.parse(request.getRequestURI());
        ResponseEntity<String> rejected = rejectNonOwnedContactPath(path, principal);
        if (rejected != null) {
            return rejected;
        }

        addressBookService.getMetadata(path.username(), path.addressBookSlug());
        ContactResource existing = contactRepository.findById(path.username(), path.addressBookSlug(), path.contactId())
                .orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(davHeaders())
                    .body("");
        }
        ResponseEntity<String> preconditionFailure = rejectFailedPreconditions(request, existing);
        if (preconditionFailure != null) {
            return preconditionFailure;
        }

        contactRepository.delete(path.username(), path.addressBookSlug(), path.contactId());
        return ResponseEntity.noContent()
                .headers(davHeaders())
                .build();
    }

    private ResponseEntity<String> mkcol(HttpServletRequest request, Principal principal) {
        CardDavPath path = CardDavPath.parse(request.getRequestURI());
        if (!principal.getName().equals(path.username())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(davHeaders())
                    .body("");
        }
        if (!path.isAddressBookCollection()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(davHeaders())
                    .body("");
        }

        addressBookService.create(path.username(), path.addressBookSlug(), path.addressBookSlug(), null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .headers(davHeaders())
                .build();
    }

    private CardDavContactReportItem contactForHref(CardDavPath requestPath, String href) {
        CardDavPath hrefPath = CardDavPath.parse(href);
        if (!requestPath.username().equals(hrefPath.username())
                || !requestPath.addressBookSlug().equals(hrefPath.addressBookSlug())
                || !hrefPath.isContactResource()) {
            return CardDavContactReportItem.missing(href);
        }

        return contactRepository.findById(hrefPath.username(), hrefPath.addressBookSlug(), hrefPath.contactId())
                .map(contact -> CardDavContactReportItem.found(href, contact))
                .orElseGet(() -> CardDavContactReportItem.missing(href));
    }

    private ResponseEntity<String> rejectFailedPreconditions(HttpServletRequest request, ContactResource existing) {
        String ifMatch = request.getHeader(HttpHeaders.IF_MATCH);
        if (ifMatch != null && !etagListMatches(ifMatch, existing)) {
            return preconditionFailed();
        }

        String ifNoneMatch = request.getHeader(HttpHeaders.IF_NONE_MATCH);
        if (ifNoneMatch != null && etagListMatches(ifNoneMatch, existing)) {
            return preconditionFailed();
        }

        return null;
    }

    private boolean etagListMatches(String header, ContactResource existing) {
        if (header.isBlank()) {
            return false;
        }
        for (String candidate : header.split(",")) {
            String etag = candidate.trim();
            if ("*".equals(etag)) {
                return existing != null;
            }
            if (existing != null && existing.etag().equals(etag)) {
                return true;
            }
        }
        return false;
    }

    private ResponseEntity<String> preconditionFailed() {
        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                .headers(davHeaders())
                .body("");
    }

    private ResponseEntity<String> rejectNonOwnedContactPath(CardDavPath path, Principal principal) {
        if (!principal.getName().equals(path.username())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .headers(davHeaders())
                    .body("");
        }
        if (!path.isContactResource()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .headers(davHeaders())
                    .body("");
        }
        return null;
    }

    private String readBody(HttpServletRequest request) {
        try {
            return new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Failed to read request body", exception);
        }
    }

    private HttpHeaders davHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("DAV", DAV_CAPABILITIES);
        headers.add(HttpHeaders.ALLOW, ALLOWED_METHODS);
        return headers;
    }

    private String depth(HttpServletRequest request) {
        String depth = request.getHeader("Depth");
        return depth == null || depth.isBlank() ? "0" : depth.trim();
    }
}
