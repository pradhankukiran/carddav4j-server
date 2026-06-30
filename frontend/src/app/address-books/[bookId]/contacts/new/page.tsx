"use client";

import Link from "next/link";
import { useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { ContactForm } from "@/components/ContactForm";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { api, ContactFields } from "@/lib/api";
import { useSession } from "@/lib/useSession";

function routeParam(value: string | string[] | undefined) {
  return Array.isArray(value) ? value[0] : value;
}

export default function NewContactPage() {
  const params = useParams();
  const router = useRouter();
  const bookId = routeParam(params.bookId);
  const { ready, session } = useSession();
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function createContact(fields: ContactFields) {
    if (!session || !bookId) {
      return;
    }

    setError(null);
    setSubmitting(true);

    try {
      await api.createContact(session, bookId, fields);
      router.push(`/address-books/${encodeURIComponent(bookId)}`);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not create contact");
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

  if (!bookId) {
    return <ErrorSummary message="Address book route is missing a book id." />;
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <Link className="govuk-back-link" href={`/address-books/${encodeURIComponent(bookId)}`}>
          Back
        </Link>
        <h1 className="govuk-heading-l">Add contact</h1>
        <ErrorSummary message={error} />
        <ContactForm
          submitting={submitting}
          submitLabel="Add contact"
          submittingLabel="Adding"
          onSubmit={createContact}
        />
      </div>
    </div>
  );
}
