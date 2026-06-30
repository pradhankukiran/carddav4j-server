package com.carddav4j.server.addressbook;

public class DuplicateAddressBookException extends RuntimeException {

    public DuplicateAddressBookException(String ownerUsername, String slug) {
        super("Address book already exists: " + ownerUsername + "/" + slug);
    }
}
