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
      <div className="app-page-heading">
        <div className="app-page-heading__title">
          <h1 className="govuk-heading-l govuk-!-margin-bottom-1">Address books</h1>
          <p className="govuk-body app-meta govuk-!-margin-bottom-0">
            Signed in as {session.displayName || session.username}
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

      {!loading && addressBooks.length === 0 ? (
        <EmptyState title="No address books yet" body="Create an address book before adding contacts." />
      ) : null}

      <div className="govuk-!-margin-top-6">
        {addressBooks.map((book) => (
          <section className="govuk-summary-card" key={book.id}>
            <div className="govuk-summary-card__title-wrapper">
              <h2 className="govuk-summary-card__title">{book.displayName}</h2>
              <ul className="govuk-summary-card__actions">
                <li className="govuk-summary-card__action">
                  <Link className="govuk-link" href={`/address-books/${book.id}`}>
                    Open<span className="govuk-visually-hidden"> {book.displayName}</span>
                  </Link>
                </li>
                <li className="govuk-summary-card__action">
                  <button className="app-link-button" type="button" onClick={() => deleteBook(book.id)}>
                    Delete<span className="govuk-visually-hidden"> {book.displayName}</span>
                  </button>
                </li>
              </ul>
            </div>
            <div className="govuk-summary-card__content">
              <dl className="govuk-summary-list">
                {book.description ? (
                  <div className="govuk-summary-list__row">
                    <dt className="govuk-summary-list__key">Description</dt>
                    <dd className="govuk-summary-list__value">{book.description}</dd>
                  </div>
                ) : null}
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
                  <dd className="govuk-summary-list__value app-break-word">{book.carddavUrl}</dd>
                </div>
              </dl>
            </div>
          </section>
        ))}
      </div>
    </>
  );
}
