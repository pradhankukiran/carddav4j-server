"use client";

import Link from "next/link";
import { FormEvent, useEffect, useState } from "react";
import { useParams } from "next/navigation";
import { AddressBook, api, Contact } from "@/lib/api";
import { EmptyState, ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { TextInput } from "@/components/FormFields";
import { useSession } from "@/lib/useSession";

function routeParam(value: string | string[] | undefined) {
  return Array.isArray(value) ? value[0] : value;
}

function percent(value: number, total: number) {
  return total === 0 ? 0 : Math.round((value / total) * 100);
}

function compactId(value: string) {
  return value.length <= 12 ? value : `${value.slice(0, 8)}...${value.slice(-4)}`;
}

export default function AddressBookContactsPage() {
  const params = useParams();
  const bookId = routeParam(params.bookId);
  const { ready, session } = useSession();
  const [book, setBook] = useState<AddressBook | null>(null);
  const [contacts, setContacts] = useState<Contact[]>([]);
  const [query, setQuery] = useState("");
  const [activeQuery, setActiveQuery] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!ready || !session || !bookId) {
      return;
    }

    let cancelled = false;

    queueMicrotask(() => {
      if (cancelled) {
        return;
      }

      setLoading(true);
      setError(null);

      Promise.all([api.getAddressBook(session, bookId), api.listContacts(session, bookId, activeQuery)])
        .then(([nextBook, nextContacts]) => {
          if (!cancelled) {
            setBook(nextBook);
            setContacts(nextContacts);
          }
        })
        .catch((caught) => {
          if (!cancelled) {
            setError(caught instanceof Error ? caught.message : "Could not load contacts");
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
  }, [activeQuery, bookId, ready, session]);

  async function deleteContact(contactId: string) {
    if (!session || !bookId) {
      return;
    }

    setError(null);

    try {
      await api.deleteContact(session, bookId, contactId);
      setContacts((current) => current.filter((contact) => contact.id !== contactId));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not delete contact");
    }
  }

  function submitSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setActiveQuery(query.trim());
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

  const contactsWithEmail = contacts.filter((contact) => contact.emails.length > 0).length;
  const contactsWithPhone = contacts.filter((contact) => contact.phones.length > 0).length;
  const contactsWithOrg = contacts.filter((contact) => Boolean(contact.organization)).length;
  const contactsWithNotes = contacts.filter((contact) => Boolean(contact.notes)).length;
  const completedFields = contacts.reduce((total, contact) => {
    return total
      + (contact.emails.length > 0 ? 1 : 0)
      + (contact.phones.length > 0 ? 1 : 0)
      + (contact.organization ? 1 : 0)
      + (contact.notes ? 1 : 0);
  }, 0);
  const possibleFields = contacts.length * 4;
  const completeness = percent(completedFields, possibleFields);

  return (
    <>
      <Link className="govuk-back-link" href="/address-books">
        Back
      </Link>
      <div className="app-page-heading">
        <div className="app-page-heading__title">
          <h1 className="govuk-heading-l govuk-!-margin-bottom-1">{book?.displayName ?? "Address book"}</h1>
          {book?.description ? <p className="govuk-body govuk-!-margin-bottom-1">{book.description}</p> : null}
          {book?.carddavUrl ? <p className="govuk-body app-meta app-break-word app-monospace">{book.carddavUrl}</p> : null}
        </div>
        <div className="app-page-heading__actions">
          <Link className="govuk-button" href={`/address-books/${encodeURIComponent(bookId)}/contacts/new`}>
            Add contact
          </Link>
          <Link
            className="govuk-button govuk-button--secondary"
            href={`/address-books/${encodeURIComponent(bookId)}/import`}
          >
            Import
          </Link>
          <Link
            className="govuk-button govuk-button--secondary"
            href={`/address-books/${encodeURIComponent(bookId)}/export`}
          >
            Export
          </Link>
        </div>
      </div>

      <ErrorSummary message={error} />

      <section className="app-metric-grid" aria-label="Address book summary">
        <div className="app-metric">
          <span className="app-metric__label">Contacts</span>
          <strong className="app-metric__value">{contacts.length}</strong>
          <span className="app-metric__meta">{activeQuery ? `Filtered by "${activeQuery}"` : "Current result set"}</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Email coverage</span>
          <strong className="app-metric__value">{percent(contactsWithEmail, contacts.length)}%</strong>
          <span className="app-metric__meta">{contactsWithEmail} contacts with email</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Phone coverage</span>
          <strong className="app-metric__value">{percent(contactsWithPhone, contacts.length)}%</strong>
          <span className="app-metric__meta">{contactsWithPhone} contacts with phone</span>
        </div>
        <div className="app-metric">
          <span className="app-metric__label">Profile completeness</span>
          <strong className="app-metric__value">{completeness}%</strong>
          <span className="app-metric__meta">Email, phone, organisation, notes</span>
        </div>
      </section>

      <div className="app-dashboard-grid">
        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Directory shape</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">Useful checks before syncing to a client.</p>
            </div>
          </div>
          <dl className="app-kv-list">
            <div>
              <dt>Organisations</dt>
              <dd>{contactsWithOrg} contacts</dd>
            </div>
            <div>
              <dt>Notes</dt>
              <dd>{contactsWithNotes} contacts</dd>
            </div>
            <div>
              <dt>Unique ETags</dt>
              <dd>{new Set(contacts.map((contact) => contact.etag)).size}</dd>
            </div>
          </dl>
        </section>

        <section className="app-panel">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Client sync</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">The URL Thunderbird or DAVx5 should use.</p>
            </div>
            <strong className="app-status app-status--ok">CardDAV</strong>
          </div>
          <dl className="app-kv-list">
            <div>
              <dt>Collection URL</dt>
              <dd className="app-break-word app-monospace">{book?.carddavUrl ?? "Loading"}</dd>
            </div>
            <div>
              <dt>Resource pattern</dt>
              <dd className="app-break-word app-monospace">{book ? `${book.carddavUrl}{contactId}.vcf` : "Loading"}</dd>
            </div>
          </dl>
        </section>
      </div>

      <section className="app-panel app-panel--wide">
        <form className="app-search-row" onSubmit={submitSearch}>
          <TextInput id="contact-search" name="q" label="Search contacts" value={query} onChange={setQuery} />
          <button className="govuk-button govuk-button--secondary" type="submit">
            Search
          </button>
          {activeQuery ? (
            <button
              className="govuk-button govuk-button--warning"
              type="button"
              onClick={() => {
                setQuery("");
                setActiveQuery("");
              }}
            >
              Clear
            </button>
          ) : null}
        </form>
      </section>

      {loading ? <LoadingMessage label="Loading contacts" /> : null}

      {!loading && contacts.length === 0 ? (
        <EmptyState title="No contacts found" body="Add a contact or import a VCF file." />
      ) : null}

      {contacts.length > 0 ? (
        <section className="app-panel app-panel--wide">
          <div className="app-panel__header">
            <div>
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">Contacts</h2>
              <p className="govuk-body-s app-meta govuk-!-margin-bottom-0">REST fields plus CardDAV sync identifiers.</p>
            </div>
          </div>
          <div className="app-table-scroll">
            <table className="govuk-table app-dense-table">
              <thead className="govuk-table__head">
                <tr className="govuk-table__row">
                  <th className="govuk-table__header" scope="col">Name</th>
                  <th className="govuk-table__header" scope="col">Organisation</th>
                  <th className="govuk-table__header" scope="col">Email</th>
                  <th className="govuk-table__header" scope="col">Phone</th>
                  <th className="govuk-table__header" scope="col">Data</th>
                  <th className="govuk-table__header" scope="col">Sync id</th>
                  <th className="govuk-table__header" scope="col">Actions</th>
                </tr>
              </thead>
              <tbody className="govuk-table__body">
                {contacts.map((contact) => {
                  const filled = [
                    contact.emails.length > 0,
                    contact.phones.length > 0,
                    Boolean(contact.organization),
                    Boolean(contact.notes),
                  ].filter(Boolean).length;

                  return (
                    <tr className="govuk-table__row" key={contact.id}>
                      <th className="govuk-table__header" scope="row">
                        {contact.fullName}
                        <span className="app-table-subtext">
                          {[contact.givenName, contact.familyName].filter(Boolean).join(" ") || "No structured name"}
                        </span>
                      </th>
                      <td className="govuk-table__cell">{contact.organization || <span className="app-muted">Not set</span>}</td>
                      <td className="govuk-table__cell">
                        {contact.emails[0] ?? <span className="app-muted">Not set</span>}
                        {contact.emails.length > 1 ? <span className="app-table-subtext">+{contact.emails.length - 1} more</span> : null}
                      </td>
                      <td className="govuk-table__cell">
                        {contact.phones[0] ?? <span className="app-muted">Not set</span>}
                        {contact.phones.length > 1 ? <span className="app-table-subtext">+{contact.phones.length - 1} more</span> : null}
                      </td>
                      <td className="govuk-table__cell">
                        <strong>{filled}/4</strong>
                        <span className="app-table-subtext">{contact.notes ? "Has notes" : "No notes"}</span>
                      </td>
                      <td className="govuk-table__cell app-monospace">
                        {compactId(contact.id)}
                        <span className="app-table-subtext">{contact.etag}</span>
                      </td>
                      <td className="govuk-table__cell">
                        <div className="app-table-actions">
                          <Link
                            className="govuk-link"
                            href={`/address-books/${encodeURIComponent(bookId)}/contacts/${encodeURIComponent(contact.id)}`}
                          >
                            Edit<span className="govuk-visually-hidden"> {contact.fullName}</span>
                          </Link>
                          <button className="app-link-button" type="button" onClick={() => deleteContact(contact.id)}>
                            Delete<span className="govuk-visually-hidden"> {contact.fullName}</span>
                          </button>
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
