import Link from "next/link";

export function ErrorSummary({ message }: { message: string | null }) {
  if (!message) {
    return null;
  }

  return (
    <div className="govuk-error-summary" data-module="govuk-error-summary" role="alert">
      <div role="alert">
        <h2 className="govuk-error-summary__title">There is a problem</h2>
        <div className="govuk-error-summary__body">
          <p className="govuk-body">{message}</p>
        </div>
      </div>
    </div>
  );
}

export function LoadingMessage({ label = "Loading" }: { label?: string }) {
  return <p className="govuk-body">{label}...</p>;
}

export function EmptyState({ title, body }: { title: string; body: string }) {
  return (
    <div className="govuk-inset-text">
      <h2 className="govuk-heading-m">{title}</h2>
      <p className="govuk-body">{body}</p>
    </div>
  );
}

export function SignInPrompt() {
  return (
    <>
      <h1 className="govuk-heading-l">Sign in required</h1>
      <p className="govuk-body">You need to sign in before managing address books and contacts.</p>
      <Link className="govuk-button" href="/login">
        Sign in
      </Link>
    </>
  );
}
