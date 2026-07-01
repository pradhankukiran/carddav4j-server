package com.carddav4j.server.carddav;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardDavController {

    private static final String DAV_CAPABILITIES = "1, 3, addressbook";
    private static final String ALLOWED_METHODS = "OPTIONS, PROPFIND, REPORT, PUT, DELETE, MKCOL";

    @RequestMapping(path = "/dav/**", method = RequestMethod.OPTIONS)
    public ResponseEntity<String> options(HttpServletRequest request, Principal principal) {
        return ResponseEntity.noContent()
                .headers(davHeaders())
                .build();
    }

    @RequestMapping("/dav/**")
    public ResponseEntity<String> handle(HttpServletRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(davHeaders())
                .body("");
    }

    private HttpHeaders davHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("DAV", DAV_CAPABILITIES);
        headers.add(HttpHeaders.ALLOW, ALLOWED_METHODS);
        return headers;
    }
}
