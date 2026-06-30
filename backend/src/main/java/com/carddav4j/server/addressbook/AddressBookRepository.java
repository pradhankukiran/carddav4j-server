package com.carddav4j.server.addressbook;

import java.util.List;
import java.util.Optional;

public interface AddressBookRepository {

    AddressBookMetadata save(AddressBookMetadata metadata);

    Optional<AddressBookMetadata> findBySlug(String ownerUsername, String slug);

    List<AddressBookMetadata> findAllByOwner(String ownerUsername);

    void delete(String ownerUsername, String slug);
}
