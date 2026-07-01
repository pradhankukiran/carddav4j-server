package com.carddav4j.server.carddav;

import com.carddav4j.server.addressbook.AddressBookResponse;
import com.carddav4j.server.contacts.ContactResource;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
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

    String principal(String username) {
        Document document = document();
        Element root = multistatus(document);

        Element prop = response(document, root, principalHref(username));
        text(document, prop, DAV_NAMESPACE, "D:displayname", username);
        collectionResourceType(document, prop);
        hrefProperty(document, prop, DAV_NAMESPACE, "D:current-user-principal", principalHref(username));
        hrefProperty(document, prop, CARDDAV_NAMESPACE, "C:addressbook-home-set", addressBooksHref(username));

        return write(document);
    }

    String addressBooks(String username, List<AddressBookResponse> addressBooks, boolean includeChildren) {
        Document document = document();
        Element root = multistatus(document);

        Element containerProp = response(document, root, addressBooksHref(username));
        text(document, containerProp, DAV_NAMESPACE, "D:displayname", "Address books");
        collectionResourceType(document, containerProp);

        if (includeChildren) {
            for (AddressBookResponse addressBook : addressBooks) {
                addressBook(document, root, username, addressBook);
            }
        }

        return write(document);
    }

    String addressBook(String username, AddressBookResponse addressBook) {
        Document document = document();
        Element root = multistatus(document);
        addressBook(document, root, username, addressBook);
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

    private void addressBook(Document document, Element root, String username, AddressBookResponse addressBook) {
        Element prop = response(document, root, addressBookHref(username, addressBook.slug()));
        text(document, prop, DAV_NAMESPACE, "D:displayname", addressBook.displayName());
        Element resourceType = element(document, DAV_NAMESPACE, "D:resourcetype");
        resourceType.appendChild(element(document, DAV_NAMESPACE, "D:collection"));
        resourceType.appendChild(element(document, CARDDAV_NAMESPACE, "C:addressbook"));
        prop.appendChild(resourceType);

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

    private Element multistatus(Document document) {
        Element root = element(document, DAV_NAMESPACE, "D:multistatus");
        root.setAttribute("xmlns:D", DAV_NAMESPACE);
        root.setAttribute("xmlns:C", CARDDAV_NAMESPACE);
        document.appendChild(root);
        return root;
    }

    private Element response(Document document, Element root, String href) {
        Element response = element(document, DAV_NAMESPACE, "D:response");
        text(document, response, DAV_NAMESPACE, "D:href", href);

        Element propstat = element(document, DAV_NAMESPACE, "D:propstat");
        Element prop = element(document, DAV_NAMESPACE, "D:prop");
        propstat.appendChild(prop);
        text(document, propstat, DAV_NAMESPACE, "D:status", "HTTP/1.1 200 OK");
        response.appendChild(propstat);
        root.appendChild(response);

        return prop;
    }

    private void contact(Document document, Element root, String href, ContactResource contact) {
        Element prop = response(document, root, href);
        text(document, prop, DAV_NAMESPACE, "D:getetag", contact.etag());
        text(document, prop, DAV_NAMESPACE, "D:getcontenttype", "text/vcard");
        text(document, prop, DAV_NAMESPACE, "D:getcontentlength", String.valueOf(contact.vcard().getBytes(StandardCharsets.UTF_8).length));
        text(document, prop, CARDDAV_NAMESPACE, "C:address-data", contact.vcard());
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

    private void hrefProperty(Document document, Element prop, String namespace, String name, String href) {
        Element property = element(document, namespace, name);
        text(document, property, DAV_NAMESPACE, "D:href", href);
        prop.appendChild(property);
    }

    private void text(Document document, Element parent, String namespace, String name, String value) {
        Element child = element(document, namespace, name);
        child.setTextContent(value);
        parent.appendChild(child);
    }

    private Element element(Document document, String namespace, String name) {
        return document.createElementNS(namespace, name);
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
}
