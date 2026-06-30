"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { ContactForm } from "@/components/ContactForm";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { api, Contact, ContactFields } from "@/lib/api";
import { useSession } from "@/lib/useSession";

function routeParam(value: string | string[] | undefined) {
  return Array.isArray(value) ? value[0] : value;
}

export default function EditContactPage() {
  const params = useParams();
  const router = useRouter();
  const bookId = routeParam(params.bookId);
  const contactId = routeParam(params.contactId);
  const { ready, session } = useSession();
  const [contact, setContact] = useState<Contact | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!ready || !session || !bookId || !contactId) {
      return;
    }

    let cancelled = false;

    queueMicrotask(() => {
      if (cancelled) {
        return;
      }

      setLoading(true);
      setError(null);

      api
        .getContact(session, bookId, contactId)
        .then((nextContact) => {
          if (!cancelled) {
            setContact(nextContact);
          }
        })
        .catch((caught) => {
          if (!cancelled) {
            setError(caught instanceof Error ? caught.message : "Could not load contact");
          }
        })
        .finally(() => {
          if (!cancelled) {
            setLoading(false);
          }
        });
    });

    return () => {
      cancelled = true;
    };
  }, [bookId, contactId, ready, session]);

  async function updateContact(fields: ContactFields) {
    if (!session || !bookId || !contactId) {
      return;
    }

    setError(null);
    setSubmitting(true);

    try {
      await api.updateContact(session, bookId, contactId, fields);
      router.push(`/address-books/${encodeURIComponent(bookId)}`);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not update contact");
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

  if (!bookId || !contactId) {
    return <ErrorSummary message="Contact route is missing an id." />;
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <Link className="govuk-back-link" href={`/address-books/${encodeURIComponent(bookId)}`}>
          Back
        </Link>
        <h1 className="govuk-heading-l">Edit contact</h1>
        <ErrorSummary message={error} />
        {loading ? <LoadingMessage label="Loading contact" /> : null}
        {contact ? (
          <ContactForm
            contact={contact}
            submitting={submitting}
            submitLabel="Save contact"
            submittingLabel="Saving"
            onSubmit={updateContact}
          />
        ) : null}
      </div>
    </div>
  );
}
