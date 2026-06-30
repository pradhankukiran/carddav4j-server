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

  return (
    <>
      <Link className="govuk-back-link" href="/address-books">
        Back
      </Link>
      <div className="app-page-heading">
        <div className="app-page-heading__title">
          <h1 className="govuk-heading-l govuk-!-margin-bottom-1">{book?.displayName ?? "Address book"}</h1>
          {book?.description ? <p className="govuk-body govuk-!-margin-bottom-1">{book.description}</p> : null}
          {book?.carddavUrl ? <p className="govuk-body app-meta app-break-word">CardDAV URL: {book.carddavUrl}</p> : null}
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

      <form className="govuk-!-margin-bottom-6" onSubmit={submitSearch}>
        <TextInput id="contact-search" name="q" label="Search contacts" value={query} onChange={setQuery} />
        <button className="govuk-button govuk-button--secondary" type="submit">
          Search
        </button>
      </form>

      {loading ? <LoadingMessage label="Loading contacts" /> : null}

      {!loading && contacts.length === 0 ? (
        <EmptyState title="No contacts found" body="Add a contact or import a VCF file." />
      ) : null}

      {contacts.length > 0 ? (
        <table className="govuk-table">
          <caption className="govuk-table__caption govuk-table__caption--m">Contacts</caption>
          <thead className="govuk-table__head">
            <tr className="govuk-table__row">
              <th className="govuk-table__header" scope="col">
                Name
              </th>
              <th className="govuk-table__header" scope="col">
                Organisation
              </th>
              <th className="govuk-table__header" scope="col">
                Contact details
              </th>
              <th className="govuk-table__header" scope="col">
                Actions
              </th>
            </tr>
          </thead>
          <tbody className="govuk-table__body">
            {contacts.map((contact) => (
              <tr className="govuk-table__row" key={contact.id}>
                <th className="govuk-table__header" scope="row">
                  {contact.fullName}
                </th>
                <td className="govuk-table__cell">{contact.organization || "Not set"}</td>
                <td className="govuk-table__cell">
                  {contact.emails[0] ? <div>{contact.emails[0]}</div> : null}
                  {contact.phones[0] ? <div>{contact.phones[0]}</div> : null}
                  {!contact.emails[0] && !contact.phones[0] ? "Not set" : null}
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
            ))}
          </tbody>
        </table>
      ) : null}
    </>
  );
}
