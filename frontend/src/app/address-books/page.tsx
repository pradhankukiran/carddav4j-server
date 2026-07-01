"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { EmptyState, ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { AddressBook, api, Contact } from "@/lib/api";
import { useSession } from "@/lib/useSession";

type AddressBookInventory = AddressBook & {
  contacts: Contact[];
};

function formatDate(value: string) {
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(value));
}

function latestBook(addressBooks: AddressBookInventory[]) {
  return addressBooks.toSorted((left, right) => Date.parse(right.updatedAt) - Date.parse(left.updatedAt))[0] ?? null;
}

function contactCoverage(contacts: Contact[]) {
  if (contacts.length === 0) {
    return 0;
  }

  const usable = contacts.filter(
    (contact) => contact.emails.length > 0 || contact.phones.length > 0 || Boolean(contact.organization),
  ).length;
  return Math.round((usable / contacts.length) * 100);
}

export default function AddressBooksPage() {
  const { ready, session, signOut } = useSession();
  const [addressBooks, setAddressBooks] = useState<AddressBookInventory[]>([]);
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
        .then(async (books) => {
          const inventory = await Promise.all(
            books.map(async (book) => ({
              ...book,
              contacts: await api.listContacts(session, book.id),
            })),
          );

          if (!cancelled) {
            setAddressBooks(inventory);
          }
        })
        .catch((caught) => {
          if (!cancelled) {
            setError(caught instanceof Error ? caught.message : "Could not load address books");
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

  async function deleteBook(bookId: string) {
    if (!session) {
      return;
    }

    setError(null);

    try {
      await api.deleteAddressBook(session, bookId);
      setAddressBooks((current) => current.filter((book) => book.id !== bookId));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not delete address book");
    }
  }

  if (!ready) {
    return <LoadingMessage />;
  }

  if (!session) {
    return <SignInPrompt />;
  }

  const totalContacts = addressBooks.reduce((total, book) => total + book.contacts.length, 0);
  const booksWithContacts = addressBooks.filter((book) => book.contacts.length > 0).length;
  const contactsWithEmail = addressBooks.flatMap((book) => book.contacts).filter((contact) => contact.emails.length > 0).length;
  const contactsWithPhone = addressBooks.flatMap((book) => book.contacts).filter((contact) => contact.phones.length > 0).length;
  const latest = latestBook(addressBooks);
  const discoveryUrl = `${api.baseUrl}/dav/${session.username}/`;

  return (
    <>
      <div className="app-page-heading">
        <div className="app-page-heading__title">
          <h1 className="govuk-heading-l govuk-!-margin-bottom-1">Contact operations</h1>
          <p className="govuk-body app-meta govuk-!-margin-bottom-0">
            Signed in as {session.displayName || session.username}. Filesystem vCard storage, REST management, and CardDAV sync are running from one backend.
          </p>
        </div>
        <div className="app-page-heading__actions">
          <Link className="govuk-button" href="/address-books/new">
            New address book
          </Link>
          <button className="govuk-button govuk-button--secondary" type="button" onClick={signOut}>
            Sign out
          </button>
        </div>
      </div>

      <ErrorSummary message={error} />

      {loading ? <LoadingMessage label="Loading address books" /> : null}

      <section className="app-metric-grid" aria-label="Workspace summary">
        <div className="app-metric">
          <span className="app-metric__label">Address books</span>
          <strong className="app-metric__value">{addressBooks.length}</strong>
          <span className="app-metric__meta">{booksWithContacts} contain contacts</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Contacts</span>
          <strong className="app-metric__value">{totalContacts}</strong>
          <span className="app-metric__meta">{contactsWithEmail} with email</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Phone coverage</span>
          <strong className="app-metric__value">{totalContacts === 0 ? 0 : Math.round((contactsWithPhone / totalContacts) * 100)}%</strong>
          <span className="app-metric__meta">{contactsWithPhone} contacts callable</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Last update</span>
          <strong className="app-metric__value app-metric__value--small">{latest ? formatDate(latest.updatedAt) : "None"}</strong>
          <span className="app-metric__meta">{latest?.displayName ?? "No data yet"}</span>
        </div>
      </section>

      <div className="app-dashboard-grid">
        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Sync endpoint</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Use this discovery URL in CardDAV clients.</p>
            </div>
            <strong className="app-status app-status--ok">Ready</strong>
          </div>
          <dl className="app-kv-list">
            <div>
              <dt>Backend</dt>
              <dd className="app-break-word">{api.baseUrl}</dd>
            </div>
            <div>
              <dt>Discovery</dt>
              <dd className="app-break-word">{discoveryUrl}</dd>
            </div>
            <div>
              <dt>Protocol surface</dt>
              <dd>OPTIONS, PROPFIND, REPORT, PUT, DELETE, MKCOL</dd>
            </div>
          </dl>
        </section>

        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Storage model</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">What the UI is driving in the backend.</p>
            </div>
          </div>
          <dl className="app-kv-list">
            <div>
              <dt>Contact format</dt>
              <dd>One `.vcf` file per contact</dd>
            </div>
            <div>
              <dt>Sync identity</dt>
              <dd>UUID filename, vCard UID, and ETag</dd>
            </div>
            <div>
              <dt>Import/export</dt>
              <dd>Bulk VCF through REST, individual resources through CardDAV</dd>
            </div>
          </dl>
        </section>
      </div>

      {!loading && addressBooks.length === 0 ? (
        <EmptyState title="No address books yet" body="Create an address book before adding contacts." />
      ) : null}

      {addressBooks.length > 0 ? (
        <section className="app-panel app-panel--wide">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Address book inventory</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Operational view across REST data and CardDAV URLs.</p>
            </div>
          </div>
          <div className="app-table-scroll">
            <table className="govuk-table app-dense-table">
              <thead className="govuk-table__head">
                <tr className="govuk-table__row">
                  <th className="govuk-table__header" scope="col">Book</th>
                  <th className="govuk-table__header" scope="col">Contacts</th>
                  <th className="govuk-table__header" scope="col">Data coverage</th>
                  <th className="govuk-table__header" scope="col">Updated</th>
                  <th className="govuk-table__header" scope="col">CardDAV URL</th>
                  <th className="govuk-table__header" scope="col">Actions</th>
                </tr>
              </thead>
              <tbody className="govuk-table__body">
                {addressBooks.map((book) => {
                  const coverage = contactCoverage(book.contacts);

                  return (
                    <tr className="govuk-table__row" key={book.id}>
                      <th className="govuk-table__header" scope="row">
                        <Link className="govuk-link" href={`/address-books/${book.id}`}>{book.displayName}</Link>
                        <span className="app-table-subtext">{book.slug}</span>
                        {book.description ? <span className="app-table-subtext">{book.description}</span> : null}
                      </th>
                      <td className="govuk-table__cell">
                        <strong>{book.contacts.length}</strong>
                        <span className="app-table-subtext">{book.contacts.filter((contact) => contact.organization).length} org-linked</span>
                      </td>
                      <td className="govuk-table__cell">
                        <div className="app-progress" aria-label={`${coverage}% contact data coverage`}>
                          <span style={{ width: `${coverage}%` }} />
                        </div>
                        <span className="app-table-subtext">{coverage}% have email, phone, or organisation</span>
                      </td>
                      <td className="govuk-table__cell">{formatDate(book.updatedAt)}</td>
                      <td className="govuk-table__cell app-break-word app-monospace">{book.carddavUrl}</td>
                      <td className="govuk-table__cell">
                        <div className="app-table-actions">
                          <Link className="govuk-link" href={`/address-books/${book.id}`}>Open</Link>
                          <Link className="govuk-link" href={`/address-books/${book.id}/import`}>Import</Link>
                          <Link className="govuk-link" href={`/address-books/${book.id}/export`}>Export</Link>
                          <button className="app-link-button" type="button" onClick={() => deleteBook(book.id)}>Delete</button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </section>
      ) : null}
    </>
  );
}
