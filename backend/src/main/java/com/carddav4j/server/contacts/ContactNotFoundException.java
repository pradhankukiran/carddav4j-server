package com.carddav4j.server.contacts;

public class ContactNotFoundException extends RuntimeException {

    public ContactNotFoundException(String ownerUsername, String addressBookSlug, String contactId) {
        super("Contact not found: " + ownerUsername + "/" + addressBookSlug + "/" + contactId);
    }
}
