package com.carddav4j.server.carddav;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

record CardDavPath(
        String username,
        String addressBookSlug,
        String contactId,
        boolean addressBooksHome
) {
    static CardDavPath parse(String requestUri) {
        String path = requestUri == null ? "" : requestUri;
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }

        List<String> segments = Arrays.stream(path.split("/"))
                .filter(segment -> !segment.isBlank())
                .map(CardDavPath::decode)
                .toList();

        if (segments.isEmpty() || !"dav".equals(segments.getFirst())) {
            return new CardDavPath(null, null, null, false);
        }

        String username = segments.size() > 1 ? segments.get(1) : null;
        boolean addressBooksHome = segments.size() == 3 && "addressbooks".equals(segments.get(2));
        String addressBookSlug = segments.size() > 3 && "addressbooks".equals(segments.get(2))
                ? segments.get(3)
                : null;
        String contactId = segments.size() > 4 ? removeVcfSuffix(segments.get(4)) : null;

        return new CardDavPath(username, addressBookSlug, contactId, addressBooksHome);
    }

    boolean isPrincipal() {
        return username != null && addressBookSlug == null && contactId == null && !addressBooksHome;
    }

    boolean isAddressBookCollection() {
        return username != null && addressBookSlug != null && contactId == null;
    }

    boolean isAddressBooksHome() {
        return username != null && addressBooksHome;
    }

    boolean isContactResource() {
        return username != null && addressBookSlug != null && contactId != null;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String removeVcfSuffix(String filename) {
        return filename.endsWith(".vcf") ? filename.substring(0, filename.length() - 4) : filename;
    }
}
