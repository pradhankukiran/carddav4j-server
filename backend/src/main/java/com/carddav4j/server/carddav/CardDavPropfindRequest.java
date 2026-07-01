package com.carddav4j.server.carddav;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

record CardDavPropfindRequest(
        boolean allProperties,
        Set<CardDavProperty> properties
) {
    static CardDavPropfindRequest all() {
        return new CardDavPropfindRequest(true, Set.of());
    }

    static CardDavPropfindRequest parse(HttpServletRequest request) {
        try {
            if (request.getContentLengthLong() <= 0) {
                return all();
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document document = factory.newDocumentBuilder().parse(request.getInputStream());
            Element root = document.getDocumentElement();

            if (hasChild(root, CardDavXmlResponseBuilder.DAV_NAMESPACE, "allprop")) {
                return all();
            }

            NodeList propNodes = root.getElementsByTagNameNS(CardDavXmlResponseBuilder.DAV_NAMESPACE, "prop");
            if (propNodes.getLength() == 0) {
                return all();
            }

            Set<CardDavProperty> properties = new LinkedHashSet<>();
            NodeList requestedNodes = propNodes.item(0).getChildNodes();
            for (int index = 0; index < requestedNodes.getLength(); index++) {
                Node node = requestedNodes.item(index);
                if (node instanceof Element element) {
                    properties.add(new CardDavProperty(
                            element.getNamespaceURI(),
                            element.getLocalName(),
                            qualifiedNameFor(element)
                    ));
                }
            }

            return new CardDavPropfindRequest(false, Set.copyOf(properties));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid CardDAV PROPFIND request", exception);
        }
    }

    private static boolean hasChild(Element root, String namespace, String localName) {
        return root.getElementsByTagNameNS(namespace, localName).getLength() > 0;
    }

    private static String qualifiedNameFor(Element element) {
        String prefix = element.getPrefix();
        return prefix == null || prefix.isBlank()
                ? element.getLocalName()
                : prefix + ":" + element.getLocalName();
    }
}
