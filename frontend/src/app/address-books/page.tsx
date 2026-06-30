"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { EmptyState, ErrorSummary, LoadingMessage, SignInPrompt } from "@/components/PageFeedback";
import { AddressBook, api } from "@/lib/api";
import { useSession } from "@/lib/useSession";

export default function AddressBooksPage() {
  const { ready, session, signOut } = useSession();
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

  return (
    <>
      <div className="app-toolbar">
        <h1 className="govuk-heading-l govuk-!-margin-bottom-0">Address books</h1>
        <Link className="govuk-button" href="/address-books/new">
          New address book
        </Link>
        <button className="govuk-button govuk-button--secondary" type="button" onClick={signOut}>
          Sign out
        </button>
      </div>

      <p className="govuk-body app-meta">Signed in as {session.displayName || session.username}</p>
      <ErrorSummary message={error} />

      {loading ? <LoadingMessage label="Loading address books" /> : null}

      {!loading && addressBooks.length === 0 ? (
        <EmptyState title="No address books yet" body="Create an address book before adding contacts." />
      ) : null}

      <div className="app-card-grid">
        {addressBooks.map((book) => (
          <section className="app-card" key={book.id}>
            <h2 className="govuk-heading-m">
              <Link href={`/address-books/${encodeURIComponent(book.id)}`}>{book.displayName}</Link>
            </h2>
            {book.description ? <p className="govuk-body">{book.description}</p> : null}
            <dl className="govuk-summary-list">
              <div className="govuk-summary-list__row">
                <dt className="govuk-summary-list__key">Contacts</dt>
                <dd className="govuk-summary-list__value">{book.contactCount}</dd>
              </div>
              <div className="govuk-summary-list__row">
                <dt className="govuk-summary-list__key">Updated</dt>
                <dd className="govuk-summary-list__value">{new Date(book.updatedAt).toLocaleString()}</dd>
              </div>
              <div className="govuk-summary-list__row">
                <dt className="govuk-summary-list__key">CardDAV URL</dt>
                <dd className="govuk-summary-list__value app-meta">{book.carddavUrl}</dd>
              </div>
            </dl>
            <div className="govuk-button-group">
              <Link className="govuk-button govuk-button--secondary" href={`/address-books/${book.id}`}>
                Open
              </Link>
              <button className="govuk-button govuk-button--warning" type="button" onClick={() => deleteBook(book.id)}>
                Delete
              </button>
            </div>
          </section>
        ))}
      </div>
    </>
  );
}
