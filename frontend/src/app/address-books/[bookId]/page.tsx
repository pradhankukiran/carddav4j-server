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
      <div className="app-toolbar">
        <h1 className="govuk-heading-l govuk-!-margin-bottom-0">{book?.displayName ?? "Address book"}</h1>
        <Link className="govuk-button" href={`/address-books/${encodeURIComponent(bookId)}/contacts/new`}>
          Add contact
        </Link>
        <Link className="govuk-button govuk-button--secondary" href={`/address-books/${encodeURIComponent(bookId)}/import`}>
          Import
        </Link>
        <Link className="govuk-button govuk-button--secondary" href={`/address-books/${encodeURIComponent(bookId)}/export`}>
          Export
        </Link>
      </div>

      {book?.description ? <p className="govuk-body">{book.description}</p> : null}
      {book?.carddavUrl ? <p className="govuk-body app-meta">CardDAV URL: {book.carddavUrl}</p> : null}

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

      <div className="app-contact-list">
        {contacts.map((contact) => (
          <article className="app-contact-row" key={contact.id}>
            <div className="app-contact-row__main">
              <h2 className="govuk-heading-m govuk-!-margin-bottom-1">{contact.fullName}</h2>
              {contact.organization ? <p className="govuk-body govuk-!-margin-bottom-1">{contact.organization}</p> : null}
              {contact.emails[0] ? <p className="govuk-body govuk-!-margin-bottom-1">{contact.emails[0]}</p> : null}
              {contact.phones[0] ? <p className="govuk-body govuk-!-margin-bottom-1">{contact.phones[0]}</p> : null}
            </div>
            <div className="app-contact-row__actions">
              <Link
                className="govuk-button govuk-button--secondary"
                href={`/address-books/${encodeURIComponent(bookId)}/contacts/${encodeURIComponent(contact.id)}`}
              >
                Edit
              </Link>
              <button
                className="govuk-button govuk-button--warning"
                type="button"
                onClick={() => deleteContact(contact.id)}
              >
                Delete
              </button>
            </div>
          </article>
        ))}
      </div>
    </>
  );
}
