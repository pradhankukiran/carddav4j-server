package com.carddav4j.server.carddav;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

record CardDavReportRequest(
        String name,
        List<String> hrefs,
        String syncToken
) {
    static CardDavReportRequest parse(HttpServletRequest request) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document document = factory.newDocumentBuilder().parse(request.getInputStream());
            String rootName = document.getDocumentElement().getLocalName();

            NodeList hrefNodes = document.getElementsByTagNameNS(CardDavXmlResponseBuilder.DAV_NAMESPACE, "href");
            List<String> hrefs = new ArrayList<>();
            for (int index = 0; index < hrefNodes.getLength(); index++) {
                String href = hrefNodes.item(index).getTextContent();
                if (href != null && !href.isBlank()) {
                    hrefs.add(href.trim());
                }
            }

            NodeList syncTokenNodes = document.getElementsByTagNameNS(CardDavXmlResponseBuilder.DAV_NAMESPACE, "sync-token");
            String syncToken = syncTokenNodes.getLength() == 0
                    ? null
                    : syncTokenNodes.item(0).getTextContent();

            return new CardDavReportRequest(rootName, List.copyOf(hrefs), normalize(syncToken));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid CardDAV REPORT request", exception);
        }
    }

    boolean isAddressBookQuery() {
        return "addressbook-query".equals(name);
    }

    boolean isAddressBookMultiget() {
        return "addressbook-multiget".equals(name);
    }

    boolean isSyncCollection() {
        return "sync-collection".equals(name);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
