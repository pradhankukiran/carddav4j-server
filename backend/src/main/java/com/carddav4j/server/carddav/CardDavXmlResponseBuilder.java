package com.carddav4j.server.carddav;

import com.carddav4j.server.addressbook.AddressBookResponse;
import com.carddav4j.server.contacts.ContactResource;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

@Component
class CardDavXmlResponseBuilder {

    static final String DAV_NAMESPACE = "DAV:";
    static final String CARDDAV_NAMESPACE = "urn:ietf:params:xml:ns:carddav";
    static final String CALENDAR_SERVER_NAMESPACE = "http://calendarserver.org/ns/";

    private static final int MAX_RESOURCE_SIZE_BYTES = 10 * 1024 * 1024;
    private static final DateTimeFormatter HTTP_DATE = DateTimeFormatter.RFC_1123_DATE_TIME.withZone(ZoneOffset.UTC);

    private static final CardDavProperty DISPLAY_NAME = CardDavProperty.dav("displayname");
    private static final CardDavProperty RESOURCE_TYPE = CardDavProperty.dav("resourcetype");
    private static final CardDavProperty CURRENT_USER_PRINCIPAL = CardDavProperty.dav("current-user-principal");
    private static final CardDavProperty GET_CONTENT_LENGTH = CardDavProperty.dav("getcontentlength");
    private static final CardDavProperty GET_CONTENT_TYPE = CardDavProperty.dav("getcontenttype");
    private static final CardDavProperty GET_ETAG = CardDavProperty.dav("getetag");
    private static final CardDavProperty GET_LAST_MODIFIED = CardDavProperty.dav("getlastmodified");
    private static final CardDavProperty SUPPORTED_REPORT_SET = CardDavProperty.dav("supported-report-set");
    private static final CardDavProperty SYNC_TOKEN = CardDavProperty.dav("sync-token");
    private static final CardDavProperty ADDRESSBOOK_HOME_SET = CardDavProperty.carddav("addressbook-home-set");
    private static final CardDavProperty ADDRESS_DATA = CardDavProperty.carddav("address-data");
    private static final CardDavProperty ADDRESSBOOK_DESCRIPTION = CardDavProperty.carddav("addressbook-description");
    private static final CardDavProperty MAX_RESOURCE_SIZE = CardDavProperty.carddav("max-resource-size");
    private static final CardDavProperty SUPPORTED_ADDRESS_DATA = CardDavProperty.carddav("supported-address-data");
    private static final CardDavProperty GET_CTAG = CardDavProperty.calendarServer("getctag");

    String principal(String username, CardDavPropfindRequest request) {
        Document document = document();
        Element root = multistatus(document);

        response(document, root, principalHref(username), request, List.of(
                xml(DISPLAY_NAME, prop -> text(document, prop, DISPLAY_NAME, username)),
                xml(RESOURCE_TYPE, prop -> collectionResourceType(document, prop)),
                xml(CURRENT_USER_PRINCIPAL, prop -> hrefProperty(document, prop, CURRENT_USER_PRINCIPAL, principalHref(username))),
                xml(ADDRESSBOOK_HOME_SET, prop -> hrefProperty(document, prop, ADDRESSBOOK_HOME_SET, addressBooksHref(username))),
                xml(SUPPORTED_REPORT_SET, prop -> supportedReportSet(document, prop))
        ));

        return write(document);
    }

    String addressBooks(
            String username,
            List<AddressBookResponse> addressBooks,
            boolean includeChildren,
            CardDavPropfindRequest request
    ) {
        Document document = document();
        Element root = multistatus(document);

        response(document, root, addressBooksHref(username), request, List.of(
                xml(DISPLAY_NAME, prop -> text(document, prop, DISPLAY_NAME, "Address books")),
                xml(RESOURCE_TYPE, prop -> collectionResourceType(document, prop)),
                xml(SUPPORTED_REPORT_SET, prop -> supportedReportSet(document, prop)),
                xml(SYNC_TOKEN, prop -> text(document, prop, SYNC_TOKEN, homeSyncToken(username, addressBooks))),
                xml(GET_CTAG, prop -> text(document, prop, GET_CTAG, homeSyncToken(username, addressBooks)))
        ));

        if (includeChildren) {
            for (AddressBookResponse addressBook : addressBooks) {
                addressBook(document, root, username, addressBook, List.of(), request);
            }
        }

        return write(document);
    }

    String addressBook(
            String username,
            AddressBookResponse addressBook,
            List<ContactResource> contacts,
            CardDavPropfindRequest request
    ) {
        Document document = document();
        Element root = multistatus(document);
        addressBook(document, root, username, addressBook, contacts, request);
        return write(document);
    }

    String contacts(List<CardDavContactReportItem> items) {
        Document document = document();
        Element root = multistatus(document);
        for (CardDavContactReportItem item : items) {
            if (item.found()) {
                contact(document, root, item.href(), item.contact());
            } else {
                missingResource(document, root, item.href());
            }
        }
        return write(document);
    }

    String syncCollection(List<CardDavContactReportItem> items, String syncToken) {
        Document document = document();
        Element root = multistatus(document);
        for (CardDavContactReportItem item : items) {
            if (item.found()) {
                contact(document, root, item.href(), item.contact());
            } else {
                missingResource(document, root, item.href());
            }
        }
        text(document, root, SYNC_TOKEN, syncToken);
        return write(document);
    }

    private void addressBook(
            Document document,
            Element root,
            String username,
            AddressBookResponse addressBook,
            List<ContactResource> contacts,
            CardDavPropfindRequest request
    ) {
        String syncToken = collectionSyncToken(addressBook, contacts);
        response(document, root, addressBookHref(username, addressBook.slug()), request, List.of(
                xml(DISPLAY_NAME, prop -> text(document, prop, DISPLAY_NAME, addressBook.displayName())),
                xml(RESOURCE_TYPE, prop -> addressBookResourceType(document, prop)),
                xml(SUPPORTED_ADDRESS_DATA, prop -> supportedAddressData(document, prop)),
                xml(SUPPORTED_REPORT_SET, prop -> supportedReportSet(document, prop)),
                xml(SYNC_TOKEN, prop -> text(document, prop, SYNC_TOKEN, syncToken)),
                xml(GET_CTAG, prop -> text(document, prop, GET_CTAG, syncToken)),
                xml(GET_LAST_MODIFIED, prop -> text(document, prop, GET_LAST_MODIFIED, HTTP_DATE.format(addressBook.updatedAt()))),
                xml(ADDRESSBOOK_DESCRIPTION, prop -> text(document, prop, ADDRESSBOOK_DESCRIPTION, addressBook.description() == null ? "" : addressBook.description())),
                xml(MAX_RESOURCE_SIZE, prop -> text(document, prop, MAX_RESOURCE_SIZE, String.valueOf(MAX_RESOURCE_SIZE_BYTES)))
        ));
    }

    private Element multistatus(Document document) {
        Element root = element(document, DAV_NAMESPACE, "D:multistatus");
        root.setAttribute("xmlns:D", DAV_NAMESPACE);
        root.setAttribute("xmlns:C", CARDDAV_NAMESPACE);
        root.setAttribute("xmlns:CS", CALENDAR_SERVER_NAMESPACE);
        document.appendChild(root);
        return root;
    }

    private void response(
            Document document,
            Element root,
            String href,
            CardDavPropfindRequest request,
            List<XmlProperty> availableProperties
    ) {
        Element response = element(document, DAV_NAMESPACE, "D:response");
        text(document, response, DAV_NAMESPACE, "D:href", href);

        Set<CardDavProperty> available = new LinkedHashSet<>();
        for (XmlProperty property : availableProperties) {
            available.add(property.property());
        }

        List<XmlProperty> selected = request.allProperties()
                ? availableProperties
                : availableProperties.stream()
                        .filter(property -> request.properties().contains(property.property()))
                        .toList();

        if (!selected.isEmpty()) {
            Element propstat = element(document, DAV_NAMESPACE, "D:propstat");
            Element prop = element(document, DAV_NAMESPACE, "D:prop");
            for (XmlProperty property : selected) {
                property.appendTo(prop);
            }
            propstat.appendChild(prop);
            text(document, propstat, DAV_NAMESPACE, "D:status", "HTTP/1.1 200 OK");
            response.appendChild(propstat);
        }

        if (!request.allProperties()) {
            List<CardDavProperty> missing = request.properties().stream()
                    .filter(property -> !available.contains(property))
                    .toList();
            if (!missing.isEmpty()) {
                Element propstat = element(document, DAV_NAMESPACE, "D:propstat");
                Element prop = element(document, DAV_NAMESPACE, "D:prop");
                for (CardDavProperty property : missing) {
                    prop.appendChild(element(document, property.namespace(), property.qualifiedName()));
                }
                propstat.appendChild(prop);
                text(document, propstat, DAV_NAMESPACE, "D:status", "HTTP/1.1 404 Not Found");
                response.appendChild(propstat);
            }
        }

        root.appendChild(response);
    }

    private void contact(Document document, Element root, String href, ContactResource contact) {
        response(document, root, href, CardDavPropfindRequest.all(), List.of(
                xml(GET_ETAG, prop -> text(document, prop, GET_ETAG, contact.etag())),
                xml(GET_CONTENT_TYPE, prop -> text(document, prop, GET_CONTENT_TYPE, "text/vcard")),
                xml(GET_CONTENT_LENGTH, prop -> text(document, prop, GET_CONTENT_LENGTH, String.valueOf(contact.vcard().getBytes(StandardCharsets.UTF_8).length))),
                xml(ADDRESS_DATA, prop -> text(document, prop, ADDRESS_DATA, contact.vcard()))
        ));
    }

    private void missingResource(Document document, Element root, String href) {
        Element response = element(document, DAV_NAMESPACE, "D:response");
        text(document, response, DAV_NAMESPACE, "D:href", href);
        text(document, response, DAV_NAMESPACE, "D:status", "HTTP/1.1 404 Not Found");
        root.appendChild(response);
    }

    private void collectionResourceType(Document document, Element prop) {
        Element resourceType = element(document, DAV_NAMESPACE, "D:resourcetype");
        resourceType.appendChild(element(document, DAV_NAMESPACE, "D:collection"));
        prop.appendChild(resourceType);
    }

    private void addressBookResourceType(Document document, Element prop) {
        Element resourceType = element(document, DAV_NAMESPACE, "D:resourcetype");
        resourceType.appendChild(element(document, DAV_NAMESPACE, "D:collection"));
        resourceType.appendChild(element(document, CARDDAV_NAMESPACE, "C:addressbook"));
        prop.appendChild(resourceType);
    }

    private void supportedAddressData(Document document, Element prop) {
        Element supportedAddressData = element(document, CARDDAV_NAMESPACE, "C:supported-address-data");
        Element vcard4 = element(document, CARDDAV_NAMESPACE, "C:address-data");
        vcard4.setAttribute("content-type", "text/vcard");
        vcard4.setAttribute("version", "4.0");
        supportedAddressData.appendChild(vcard4);
        Element vcard3 = element(document, CARDDAV_NAMESPACE, "C:address-data");
        vcard3.setAttribute("content-type", "text/vcard");
        vcard3.setAttribute("version", "3.0");
        supportedAddressData.appendChild(vcard3);
        prop.appendChild(supportedAddressData);
    }

    private void supportedReportSet(Document document, Element prop) {
        Element supportedReportSet = element(document, DAV_NAMESPACE, "D:supported-report-set");
        supportedReportSet.appendChild(supportedReport(document, CARDDAV_NAMESPACE, "C:addressbook-query"));
        supportedReportSet.appendChild(supportedReport(document, CARDDAV_NAMESPACE, "C:addressbook-multiget"));
        supportedReportSet.appendChild(supportedReport(document, DAV_NAMESPACE, "D:sync-collection"));
        prop.appendChild(supportedReportSet);
    }

    private Element supportedReport(Document document, String namespace, String reportName) {
        Element supportedReport = element(document, DAV_NAMESPACE, "D:supported-report");
        Element report = element(document, DAV_NAMESPACE, "D:report");
        report.appendChild(element(document, namespace, reportName));
        supportedReport.appendChild(report);
        return supportedReport;
    }

    private void hrefProperty(Document document, Element prop, CardDavProperty property, String href) {
        Element propertyElement = element(document, property.namespace(), property.qualifiedName());
        text(document, propertyElement, DAV_NAMESPACE, "D:href", href);
        prop.appendChild(propertyElement);
    }

    private void text(Document document, Element parent, CardDavProperty property, String value) {
        text(document, parent, property.namespace(), property.qualifiedName(), value);
    }

    private void text(Document document, Element parent, String namespace, String name, String value) {
        Element child = element(document, namespace, name);
        child.setTextContent(value);
        parent.appendChild(child);
    }

    private Element element(Document document, String namespace, String name) {
        return document.createElementNS(namespace, name);
    }

    private XmlProperty xml(CardDavProperty property, XmlAppender appender) {
        return new XmlProperty(property, appender);
    }

    private String homeSyncToken(String username, List<AddressBookResponse> addressBooks) {
        List<String> parts = new ArrayList<>();
        parts.add(username);
        for (AddressBookResponse addressBook : addressBooks) {
            parts.add(addressBook.slug());
            parts.add(addressBook.updatedAt().toString());
            parts.add(String.valueOf(addressBook.contactCount()));
        }
        return token(parts);
    }

    String collectionSyncToken(AddressBookResponse addressBook, List<ContactResource> contacts) {
        List<String> parts = new ArrayList<>();
        parts.add(addressBook.slug());
        parts.add(addressBook.updatedAt().toString());
        for (ContactResource contact : contacts) {
            parts.add(contact.id());
            parts.add(contact.etag());
        }
        return token(parts);
    }

    private String token(List<String> parts) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String part : parts) {
                digest.update(part.getBytes(StandardCharsets.UTF_8));
                digest.update((byte) 0);
            }
            return "carddav4j:" + HexFormat.of().formatHex(digest.digest());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to calculate sync token", exception);
        }
    }

    private Document document() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder().newDocument();
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create XML document", exception);
        }
    }

    private String write(Document document) {
        try {
            StringWriter writer = new StringWriter();
            var transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            return writer.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to write XML document", exception);
        }
    }

    static String principalHref(String username) {
        return "/dav/" + username + "/";
    }

    static String addressBooksHref(String username) {
        return "/dav/" + username + "/addressbooks/";
    }

    static String addressBookHref(String username, String slug) {
        return addressBooksHref(username) + slug + "/";
    }

    static String contactHref(String username, String slug, String contactId) {
        return addressBookHref(username, slug) + contactId + ".vcf";
    }

    private record XmlProperty(CardDavProperty property, XmlAppender appender) {
        void appendTo(Element prop) {
            appender.appendTo(prop);
        }
    }

    @FunctionalInterface
    private interface XmlAppender {
        void appendTo(Element prop);
    }
}
