package com.carddav4j.server.contacts;

import java.util.List;
import java.util.Optional;

public interface ContactRepository {

    ContactResource save(String ownerUsername, String addressBookSlug, String contactId, String vcard);

    Optional<ContactResource> findById(String ownerUsername, String addressBookSlug, String contactId);

    List<ContactResource> findAll(String ownerUsername, String addressBookSlug);

    void delete(String ownerUsername, String addressBookSlug, String contactId);
}
