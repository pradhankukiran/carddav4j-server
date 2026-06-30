package com.carddav4j.server.addressbook;

import com.carddav4j.server.config.AppProperties;
import com.carddav4j.server.contacts.ContactRepository;
import com.carddav4j.server.storage.StoragePaths;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AddressBookService {

    private final AddressBookRepository addressBookRepository;
    private final ContactRepository contactRepository;
    private final StoragePaths storagePaths;
    private final AppProperties appProperties;
    private final Clock clock;

    public AddressBookService(
            AddressBookRepository addressBookRepository,
            ContactRepository contactRepository,
            StoragePaths storagePaths,
            AppProperties appProperties,
            Clock clock
    ) {
        this.addressBookRepository = addressBookRepository;
        this.contactRepository = contactRepository;
        this.storagePaths = storagePaths;
        this.appProperties = appProperties;
        this.clock = clock;
    }

    public List<AddressBookResponse> list(String ownerUsername) {
        return addressBookRepository.findAllByOwner(ownerUsername).stream()
                .map(this::toResponse)
                .toList();
    }

    public AddressBookResponse create(String ownerUsername, String slug, String displayName, String description) {
        String normalizedOwner = storagePaths.normalizeUsername(ownerUsername);
        String normalizedSlug = storagePaths.normalizeSlug(slugOrDisplayName(slug, displayName));
        String normalizedDisplayName = normalizeDisplayName(displayName, normalizedSlug);

        if (addressBookRepository.findBySlug(normalizedOwner, normalizedSlug).isPresent()) {
            throw new DuplicateAddressBookException(normalizedOwner, normalizedSlug);
        }

        Instant now = Instant.now(clock);
        AddressBookMetadata metadata = new AddressBookMetadata(
                normalizedSlug,
                normalizedSlug,
                normalizedDisplayName,
                normalizeOptional(description),
                normalizedOwner,
                now,
                now,
                List.of()
        );

        return toResponse(addressBookRepository.save(metadata));
    }

    public AddressBookResponse get(String ownerUsername, String slug) {
        return toResponse(getMetadata(ownerUsername, slug));
    }

    public AddressBookResponse update(String ownerUsername, String slug, String displayName, String description) {
        AddressBookMetadata existing = getMetadata(ownerUsername, slug);
        AddressBookMetadata updated = new AddressBookMetadata(
                existing.id(),
                existing.slug(),
                displayName == null ? existing.displayName() : normalizeDisplayName(displayName, existing.slug()),
                description == null ? existing.description() : normalizeOptional(description),
                existing.ownerUsername(),
                existing.createdAt(),
                Instant.now(clock),
                existing.shares()
        );
        return toResponse(addressBookRepository.save(updated));
    }

    public void delete(String ownerUsername, String slug) {
        getMetadata(ownerUsername, slug);
        addressBookRepository.delete(ownerUsername, slug);
    }

    public AddressBookMetadata getMetadata(String ownerUsername, String slug) {
        String normalizedOwner = storagePaths.normalizeUsername(ownerUsername);
        String normalizedSlug = storagePaths.normalizeSlug(slug);
        return addressBookRepository.findBySlug(normalizedOwner, normalizedSlug)
                .orElseThrow(() -> new AddressBookNotFoundException(normalizedOwner, normalizedSlug));
    }

    private AddressBookResponse toResponse(AddressBookMetadata metadata) {
        int contactCount = contactRepository.findAll(metadata.ownerUsername(), metadata.slug()).size();
        return new AddressBookResponse(
                metadata.id(),
                metadata.slug(),
                metadata.displayName(),
                metadata.description(),
                contactCount,
                carddavUrl(metadata.ownerUsername(), metadata.slug()),
                metadata.updatedAt()
        );
    }

    private String carddavUrl(String ownerUsername, String slug) {
        String baseUrl = appProperties.publicBaseUrl().replaceAll("/+$", "");
        return baseUrl + "/dav/" + ownerUsername + "/addressbooks/" + slug + "/";
    }

    private String slugOrDisplayName(String slug, String displayName) {
        if (slug != null && !slug.isBlank()) {
            return slug.trim();
        }
        return normalizeDisplayName(displayName, "addressbook")
                .toLowerCase()
                .replaceAll("[^a-z0-9._-]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }

    private String normalizeDisplayName(String displayName, String fallback) {
        String normalized = displayName == null ? "" : displayName.trim();
        return normalized.isBlank() ? fallback : normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isBlank() ? null : normalized;
    }
}
