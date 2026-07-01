package com.carddav4j.server.carddav;

import com.carddav4j.server.contacts.ContactResource;

record CardDavContactReportItem(
        String href,
        ContactResource contact,
        boolean found
) {
    static CardDavContactReportItem found(String href, ContactResource contact) {
        return new CardDavContactReportItem(href, contact, true);
    }

    static CardDavContactReportItem missing(String href) {
        return new CardDavContactReportItem(href, null, false);
    }
}
