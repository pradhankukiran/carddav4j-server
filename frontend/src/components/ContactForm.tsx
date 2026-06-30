import type { Contact, ContactFields } from "@/lib/api";
import { TextareaInput, TextInput } from "@/components/FormFields";

type ContactFormProps = {
  contact?: Contact;
  submitting: boolean;
  submitLabel: string;
  submittingLabel: string;
  onSubmit: (fields: ContactFields) => void;
};

function lines(value: FormDataEntryValue | null) {
  return String(value ?? "")
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter(Boolean);
}

export function contactFieldsFromForm(formData: FormData): ContactFields {
  return {
    fullName: String(formData.get("fullName") ?? "").trim(),
    givenName: String(formData.get("givenName") ?? "").trim(),
    familyName: String(formData.get("familyName") ?? "").trim(),
    organization: String(formData.get("organization") ?? "").trim(),
    emails: lines(formData.get("emails")),
    phones: lines(formData.get("phones")),
    notes: String(formData.get("notes") ?? "").trim(),
  };
}

export function ContactForm({
  contact,
  submitting,
  submitLabel,
  submittingLabel,
  onSubmit,
}: ContactFormProps) {
  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        onSubmit(contactFieldsFromForm(new FormData(event.currentTarget)));
      }}
    >
      <TextInput id="fullName" name="fullName" label="Full name" defaultValue={contact?.fullName} required />
      <TextInput id="givenName" name="givenName" label="Given name" defaultValue={contact?.givenName ?? ""} />
      <TextInput id="familyName" name="familyName" label="Family name" defaultValue={contact?.familyName ?? ""} />
      <TextInput
        id="organization"
        name="organization"
        label="Organisation"
        defaultValue={contact?.organization ?? ""}
      />
      <TextareaInput
        id="emails"
        name="emails"
        label="Email addresses"
        defaultValue={(contact?.emails ?? []).join("\n")}
        rows={3}
      />
      <TextareaInput
        id="phones"
        name="phones"
        label="Phone numbers"
        defaultValue={(contact?.phones ?? []).join("\n")}
        rows={3}
      />
      <TextareaInput id="notes" name="notes" label="Notes" defaultValue={contact?.notes ?? ""} />
      <button className="govuk-button" type="submit" disabled={submitting}>
        {submitting ? submittingLabel : submitLabel}
      </button>
    </form>
  );
}
