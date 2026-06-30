package com.carddav4j.server.contacts;

import com.carddav4j.server.addressbook.AddressBookService;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final AddressBookService addressBookService;
    private final ContactRepository contactRepository;
    private final VCardContactMapper contactMapper;

    public ContactService(
            AddressBookService addressBookService,
            ContactRepository contactRepository,
            VCardContactMapper contactMapper
    ) {
        this.addressBookService = addressBookService;
        this.contactRepository = contactRepository;
        this.contactMapper = contactMapper;
    }

    public List<ContactResponse> list(String ownerUsername, String addressBookSlug, String query) {
        addressBookService.getMetadata(ownerUsername, addressBookSlug);
        String normalizedQuery = normalizeQuery(query);
        return contactRepository.findAll(ownerUsername, addressBookSlug).stream()
                .map(contactMapper::toResponse)
                .filter(response -> matchesQuery(response, normalizedQuery))
                .toList();
    }

    public ContactResponse create(String ownerUsername, String addressBookSlug, ContactFields fields) {
        addressBookService.getMetadata(ownerUsername, addressBookSlug);
        String contactId = UUID.randomUUID().toString();
        String vcard = contactMapper.toVcard(contactId, fields);
        return contactMapper.toResponse(contactRepository.save(ownerUsername, addressBookSlug, contactId, vcard));
    }

    public ContactResponse get(String ownerUsername, String addressBookSlug, String contactId) {
        addressBookService.getMetadata(ownerUsername, addressBookSlug);
        return contactMapper.toResponse(getResource(ownerUsername, addressBookSlug, contactId));
    }

    public ContactResponse update(String ownerUsername, String addressBookSlug, String contactId, ContactFields fields) {
        addressBookService.getMetadata(ownerUsername, addressBookSlug);
        getResource(ownerUsername, addressBookSlug, contactId);
        String vcard = contactMapper.toVcard(contactId, fields);
        return contactMapper.toResponse(contactRepository.save(ownerUsername, addressBookSlug, contactId, vcard));
    }

    public void delete(String ownerUsername, String addressBookSlug, String contactId) {
        addressBookService.getMetadata(ownerUsername, addressBookSlug);
        getResource(ownerUsername, addressBookSlug, contactId);
        contactRepository.delete(ownerUsername, addressBookSlug, contactId);
    }

    private ContactResource getResource(String ownerUsername, String addressBookSlug, String contactId) {
        return contactRepository.findById(ownerUsername, addressBookSlug, contactId)
                .orElseThrow(() -> new ContactNotFoundException(ownerUsername, addressBookSlug, contactId));
    }

    private String normalizeQuery(String query) {
        return query == null || query.isBlank()
                ? null
                : query.trim().toLowerCase(Locale.ROOT);
    }

    private boolean matchesQuery(ContactResponse response, String query) {
        if (query == null) {
            return true;
        }

        return contains(response.fullName(), query)
                || contains(response.givenName(), query)
                || contains(response.familyName(), query)
                || contains(response.organization(), query)
                || response.emails().stream().anyMatch(email -> contains(email, query))
                || response.phones().stream().anyMatch(phone -> contains(phone, query));
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}
