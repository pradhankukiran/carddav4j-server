package com.carddav4j.server.addressbook;

public class AddressBookNotFoundException extends RuntimeException {

    public AddressBookNotFoundException(String ownerUsername, String slug) {
        super("Address book not found: " + ownerUsername + "/" + slug);
    }
}
