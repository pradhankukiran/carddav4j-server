package com.carddav4j.server.carddav;

import com.carddav4j.server.addressbook.AddressBookResponse;
import com.carddav4j.server.addressbook.AddressBookService;
import jakarta.servlet.http.HttpServletRequest;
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
    private final CardDavXmlResponseBuilder xmlResponseBuilder;

    public CardDavController(AddressBookService addressBookService, CardDavXmlResponseBuilder xmlResponseBuilder) {
        this.addressBookService = addressBookService;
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

        String body;
        if (path.isPrincipal()) {
            body = xmlResponseBuilder.principal(path.username());
        } else if (path.isAddressBooksHome()) {
            List<AddressBookResponse> addressBooks = addressBookService.list(path.username());
            body = xmlResponseBuilder.addressBooks(path.username(), addressBooks, "1".equals(depth(request)));
        } else if (path.isAddressBookCollection()) {
            AddressBookResponse addressBook = addressBookService.get(path.username(), path.addressBookSlug());
            body = xmlResponseBuilder.addressBook(path.username(), addressBook);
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
