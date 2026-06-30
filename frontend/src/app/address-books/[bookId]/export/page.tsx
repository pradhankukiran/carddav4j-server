"use client";

import Link from "next/link";
import { useState } from "react";
import { useParams } from "next/navigation";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { api } from "@/lib/api";
import { useSession } from "@/lib/useSession";

function routeParam(value: string | string[] | undefined) {
  return Array.isArray(value) ? value[0] : value;
}

export default function ExportContactsPage() {
  const params = useParams();
  const bookId = routeParam(params.bookId);
  const { ready, session } = useSession();
  const [error, setError] = useState<string | null>(null);
  const [downloading, setDownloading] = useState(false);

  async function downloadExport() {
    if (!session || !bookId) {
      return;
    }

    setError(null);
    setDownloading(true);

    try {
      const blob = await api.exportContacts(session, bookId);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `${bookId}.vcf`;
      link.click();
      URL.revokeObjectURL(url);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not export contacts");
    } finally {
      setDownloading(false);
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
        <h1 className="govuk-heading-l">Export contacts</h1>
        <ErrorSummary message={error} />
        <p className="govuk-body">Download this address book as one VCF file.</p>
        <button className="govuk-button" type="button" onClick={downloadExport} disabled={downloading}>
          {downloading ? "Preparing download" : "Download VCF"}
        </button>
      </div>
    </div>
  );
}
