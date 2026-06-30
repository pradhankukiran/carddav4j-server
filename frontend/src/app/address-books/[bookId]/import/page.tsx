"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useParams } from "next/navigation";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { api, ImportResult } from "@/lib/api";
import { useSession } from "@/lib/useSession";

function routeParam(value: string | string[] | undefined) {
  return Array.isArray(value) ? value[0] : value;
}

export default function ImportContactsPage() {
  const params = useParams();
  const bookId = routeParam(params.bookId);
  const { ready, session } = useSession();
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<ImportResult | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!session || !bookId) {
      return;
    }

    const formData = new FormData(event.currentTarget);
    const file = formData.get("file");

    if (!(file instanceof File) || file.size === 0) {
      setError("Choose a VCF file to import.");
      return;
    }

    setError(null);
    setResult(null);
    setSubmitting(true);

    try {
      setResult(await api.importContacts(session, bookId, file));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not import contacts");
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
        <h1 className="govuk-heading-l">Import contacts</h1>
        <ErrorSummary message={error} />
        {result ? (
          <div className="govuk-notification-banner govuk-notification-banner--success" role="alert">
            <div className="govuk-notification-banner__header">
              <h2 className="govuk-notification-banner__title">Success</h2>
            </div>
            <div className="govuk-notification-banner__content">
              <p className="govuk-body">
                Imported {result.imported} contacts. Skipped {result.skipped}.
              </p>
              {result.errors.length > 0 ? <p className="govuk-body">{result.errors.join(", ")}</p> : null}
            </div>
          </div>
        ) : null}
        <form onSubmit={handleSubmit}>
          <div className="govuk-form-group">
            <label className="govuk-label" htmlFor="file">
              VCF file
            </label>
            <input className="govuk-file-upload" id="file" name="file" type="file" accept=".vcf,text/vcard" />
          </div>
          <button className="govuk-button" type="submit" disabled={submitting}>
            {submitting ? "Importing" : "Import contacts"}
          </button>
        </form>
      </div>
    </div>
  );
}
