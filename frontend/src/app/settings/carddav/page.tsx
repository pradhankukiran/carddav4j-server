"use client";

import { useEffect, useState } from "react";
import { AddressBook, api } from "@/lib/api";
import { ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { useSession } from "@/lib/useSession";

const methods = ["OPTIONS", "PROPFIND", "REPORT", "PUT", "DELETE", "MKCOL"];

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

  const discoveryUrl = `${api.baseUrl}/dav/${session.username}/`;

  return (
    <>
      <div className="app-page-heading">
        <div className="app-page-heading__title">
          <h1 className="govuk-heading-l govuk-!-margin-bottom-1">Sync settings</h1>
          <p className="govuk-body app-meta govuk-!-margin-bottom-0">
            CardDAV client configuration, collection URLs, and supported WebDAV methods.
          </p>
        </div>
      </div>

      <ErrorSummary message={error} />
      {loading ? <LoadingMessage label="Loading settings" /> : null}

      <section className="app-metric-grid" aria-label="CardDAV summary">
        <div className="app-metric">
          <span className="app-metric__label">Collections</span>
          <strong className="app-metric__value">{addressBooks.length}</strong>
          <span className="app-metric__meta">Address books exposed to clients</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Methods</span>
          <strong className="app-metric__value">{methods.length}</strong>
          <span className="app-metric__meta">WebDAV/CardDAV operations</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Auth</span>
          <strong className="app-metric__value app-metric__value--small">Basic</strong>
          <span className="app-metric__meta">Same username and password as UI</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Data format</span>
          <strong className="app-metric__value app-metric__value--small">vCard</strong>
          <span className="app-metric__meta">Stored as `.vcf` resources</span>
        </div>
      </section>

      <div className="app-dashboard-grid">
        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Account endpoint</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Use these values when adding a CardDAV account.</p>
            </div>
            <strong className="app-status app-status--ok">Ready</strong>
          </div>
          <dl className="app-kv-list">
            <div>
              <dt>Server</dt>
              <dd className="app-break-word app-monospace">{api.baseUrl}</dd>
            </div>
            <div>
              <dt>Username</dt>
              <dd>{session.username}</dd>
            </div>
            <div>
              <dt>Discovery URL</dt>
              <dd className="app-break-word app-monospace">{discoveryUrl}</dd>
            </div>
          </dl>
        </section>

        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Protocol capabilities</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Implemented server operations.</p>
            </div>
          </div>
          <div className="app-tag-list">
            {methods.map((method) => (
              <span className="app-protocol-tag" key={method}>{method}</span>
            ))}
          </div>
          <dl className="app-kv-list app-kv-list--compact">
            <div>
              <dt>Discovery</dt>
              <dd>Principal and address book home set</dd>
            </div>
            <div>
              <dt>Read sync</dt>
              <dd>addressbook-query and addressbook-multiget</dd>
            </div>
            <div>
              <dt>Write sync</dt>
              <dd>PUT, DELETE, and MKCOL</dd>
            </div>
          </dl>
        </section>
      </div>

      <section className="app-panel app-panel--wide">
        <div className="app-panel__header">
          <div>
            <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Collection URLs</h2>
            <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">One CardDAV collection per address book.</p>
          </div>
        </div>

        {addressBooks.length === 0 ? (
          <p className="govuk-body">Create an address book to get a CardDAV URL.</p>
        ) : (
          <div className="app-table-scroll">
            <table className="govuk-table app-dense-table">
              <thead className="govuk-table__head">
                <tr className="govuk-table__row">
                  <th className="govuk-table__header" scope="col">Address book</th>
                  <th className="govuk-table__header" scope="col">Contacts</th>
                  <th className="govuk-table__header" scope="col">Collection URL</th>
                  <th className="govuk-table__header" scope="col">Resource path</th>
                </tr>
              </thead>
              <tbody className="govuk-table__body">
                {addressBooks.map((book) => (
                  <tr className="govuk-table__row" key={book.id}>
                    <th className="govuk-table__header" scope="row">
                      {book.displayName}
                      <span className="app-table-subtext">{book.slug}</span>
                    </th>
                    <td className="govuk-table__cell">{book.contactCount}</td>
                    <td className="govuk-table__cell app-break-word app-monospace">{book.carddavUrl}</td>
                    <td className="govuk-table__cell app-break-word app-monospace">{`${book.carddavUrl}{contactId}.vcf`}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="app-panel app-panel--wide">
        <div className="app-panel__header">
          <div>
            <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Raw connection summary</h2>
            <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Copyable values for manual client setup or demos.</p>
          </div>
        </div>
        <dl className="govuk-summary-list">
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Server</dt>
            <dd className="govuk-summary-list__value app-break-word app-monospace">{api.baseUrl}</dd>
          </div>
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Username</dt>
            <dd className="govuk-summary-list__value">{session.username}</dd>
          </div>
          <div className="govuk-summary-list__row">
            <dt className="govuk-summary-list__key">Discovery URL</dt>
            <dd className="govuk-summary-list__value app-break-word app-monospace">{discoveryUrl}</dd>
          </div>
        </dl>
      </section>
    </>
  );
}
