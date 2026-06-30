"use client";

import { useEffect, useState } from "react";
import { AddressBook, api } from "@/lib/api";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { useSession } from "@/lib/useSession";

export default function CardDavSettingsPage() {
  const { ready, session } = useSession();
  const [addressBooks, setAddressBooks] = useState<AddressBook[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!ready || !session) {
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
        .listAddressBooks(session)
        .then((books) => {
          if (!cancelled) {
            setAddressBooks(books);
          }
        })
        .catch((caught) => {
          if (!cancelled) {
            setError(caught instanceof Error ? caught.message : "Could not load CardDAV settings");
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
  }, [ready, session]);

  if (!ready) {
    return <LoadingMessage />;
  }

  if (!session) {
    return <SignInPrompt />;
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <h1 className="govuk-heading-l">CardDAV settings</h1>
        <ErrorSummary message={error} />
        {loading ? <LoadingMessage label="Loading settings" /> : null}

        <dl className="govuk-summary-list">
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Server</dt>
            <dd className="govuk-summary-list__value">{api.baseUrl}</dd>
          </div>
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Username</dt>
            <dd className="govuk-summary-list__value">{session.username}</dd>
          </div>
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Discovery URL</dt>
            <dd className="govuk-summary-list__value">{`${api.baseUrl}/dav/${session.username}/`}</dd>
          </div>
        </dl>

        <h2 className="govuk-heading-m">Address book URLs</h2>
        {addressBooks.length === 0 ? (
          <p className="govuk-body">Create an address book to get a CardDAV URL.</p>
        ) : (
          <table className="govuk-table">
            <caption className="govuk-table__caption govuk-table__caption--s">Use these in Thunderbird or DAVx5.</caption>
            <thead className="govuk-table__head">
              <tr className="govuk-table__row">
                <th className="govuk-table__header" scope="col">
                  Address book
                </th>
                <th className="govuk-table__header" scope="col">
                  URL
                </th>
              </tr>
            </thead>
            <tbody className="govuk-table__body">
              {addressBooks.map((book) => (
                <tr className="govuk-table__row" key={book.id}>
                  <th className="govuk-table__header" scope="row">
                    {book.displayName}
                  </th>
                  <td className="govuk-table__cell app-meta">{book.carddavUrl}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
