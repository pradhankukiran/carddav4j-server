package com.carddav4j.server.contacts;

import ezvcard.Ezvcard;
import ezvcard.VCard;
import ezvcard.VCardVersion;
import ezvcard.property.Email;
import ezvcard.property.FormattedName;
import ezvcard.property.Note;
import ezvcard.property.Organization;
import ezvcard.property.StructuredName;
import ezvcard.property.Telephone;
import ezvcard.property.Uid;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class VCardContactMapper {

    public String toVcard(String contactId, ContactFields fields) {
        VCard vcard = toVCardObject(contactId, fields);
        return write(List.of(vcard));
    }

    public String write(List<VCard> vcards) {
        return Ezvcard.write(vcards)
                .version(VCardVersion.V3_0)
                .go();
    }

    public List<VCard> parseAll(String vcardText) {
        return Ezvcard.parse(vcardText).all();
    }

    public String ensureSingleUidAndWrite(String vcardText, String contactId) {
        List<VCard> vcards = parseAll(vcardText);
        if (vcards.size() != 1) {
            throw new IllegalArgumentException("CardDAV PUT must contain exactly one vCard");
        }
        return ensureUidAndWrite(vcards.getFirst(), contactId);
    }

    public ContactResponse toResponse(ContactResource resource) {
        return toResponse(resource.id(), resource.vcard(), resource.etag());
    }

    public ContactResponse toResponse(String contactId, String vcardText, String etag) {
        return toResponse(contactId, parseFirst(vcardText), etag);
    }

    public String ensureUidAndWrite(VCard vcard, String contactId) {
        vcard.setUid(new Uid(contactId));
        return write(List.of(vcard));
    }

    public ContactFields toFields(VCard vcard) {
        FormattedName formattedName = vcard.getFormattedName();
        StructuredName structuredName = vcard.getStructuredName();
        Organization organization = vcard.getOrganization();

        String fullName = formattedName == null ? "" : formattedName.getValue();
        String givenName = structuredName == null ? null : structuredName.getGiven();
        String familyName = structuredName == null ? null : structuredName.getFamily();
        String organizationName = organization == null || organization.getValues().isEmpty()
                ? null
                : organization.getValues().getFirst();
        String notes = vcard.getNotes().stream()
                .map(Note::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse(null);

        return new ContactFields(
                fullName,
                givenName,
                familyName,
                vcard.getEmails().stream().map(Email::getValue).toList(),
                vcard.getTelephoneNumbers().stream().map(Telephone::getText).toList(),
                organizationName,
                notes
        );
    }

    private VCard toVCardObject(String contactId, ContactFields fields) {
        VCard vcard = new VCard();
        vcard.setUid(new Uid(contactId));
        vcard.setFormattedName(fields.fullName().trim());

        if (hasText(fields.givenName()) || hasText(fields.familyName())) {
            StructuredName structuredName = new StructuredName();
            structuredName.setGiven(trimToNull(fields.givenName()));
            structuredName.setFamily(trimToNull(fields.familyName()));
            vcard.setStructuredName(structuredName);
        }

        fields.emails().forEach(vcard::addEmail);
        fields.phones().forEach(vcard::addTelephoneNumber);

        if (hasText(fields.organization())) {
            vcard.setOrganization(fields.organization().trim());
        }
        if (hasText(fields.notes())) {
            vcard.addNote(fields.notes().trim());
        }

        return vcard;
    }

    private ContactResponse toResponse(String contactId, VCard vcard, String etag) {
        ContactFields fields = toFields(vcard);
        return new ContactResponse(
                contactId,
                fields.fullName(),
                fields.givenName(),
                fields.familyName(),
                fields.emails(),
                fields.phones(),
                fields.organization(),
                fields.notes(),
                etag
        );
    }

    private VCard parseFirst(String vcardText) {
        VCard vcard = Ezvcard.parse(vcardText).first();
        if (vcard == null) {
            throw new IllegalArgumentException("vCard data did not contain a contact");
        }
        return vcard;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }
}
