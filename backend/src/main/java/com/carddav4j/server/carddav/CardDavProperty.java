package com.carddav4j.server.carddav;

record CardDavProperty(String namespace, String localName, String qualifiedName) {

    static CardDavProperty dav(String localName) {
        return new CardDavProperty(CardDavXmlResponseBuilder.DAV_NAMESPACE, localName, "D:" + localName);
    }

    static CardDavProperty carddav(String localName) {
        return new CardDavProperty(CardDavXmlResponseBuilder.CARDDAV_NAMESPACE, localName, "C:" + localName);
    }

    static CardDavProperty calendarServer(String localName) {
        return new CardDavProperty(CardDavXmlResponseBuilder.CALENDAR_SERVER_NAMESPACE, localName, "CS:" + localName);
    }
}
