"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { TextareaInput, TextInput } from "@/components/FormFields";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { api } from "@/lib/api";
import { useSession } from "@/lib/useSession";

export default function NewAddressBookPage() {
  const router = useRouter();
  const { ready, session } = useSession();
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!session) {
      return;
    }

    setError(null);
    setSubmitting(true);

    const formData = new FormData(event.currentTarget);
    const slug = String(formData.get("slug") ?? "").trim();
    const displayName = String(formData.get("displayName") ?? "").trim();
    const description = String(formData.get("description") ?? "").trim();

    try {
      const book = await api.createAddressBook(session, {
        slug: slug || undefined,
        displayName,
        description,
      });
      router.push(`/address-books/${encodeURIComponent(book.id)}`);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not create address book");
    } finally {
      setSubmitting(false);
    }
  }

  if (!ready) {
    return <LoadingMessage />;
  }

  if (!session) {
    return <SignInPrompt />;
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <Link className="govuk-back-link" href="/address-books">
          Back
        </Link>
        <h1 className="govuk-heading-l">New address book</h1>
        <ErrorSummary message={error} />
        <form onSubmit={handleSubmit}>
          <TextInput id="displayName" name="displayName" label="Name" required />
          <TextInput id="slug" name="slug" label="Slug" hint="Optional. Leave blank to generate one." />
          <TextareaInput id="description" name="description" label="Description" />
          <button className="govuk-button" type="submit" disabled={submitting}>
            {submitting ? "Creating" : "Create address book"}
          </button>
        </form>
      </div>
    </div>
  );
}
