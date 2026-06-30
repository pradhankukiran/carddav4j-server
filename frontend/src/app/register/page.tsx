"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { TextInput } from "@/components/FormFields";
import { ErrorSummary } from "@/components/PageFeedback";
import { api } from "@/lib/api";
import { useSession } from "@/lib/useSession";

export default function RegisterPage() {
  const router = useRouter();
  const { setSession } = useSession();
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setSubmitting(true);

    const formData = new FormData(event.currentTarget);
    const username = String(formData.get("username") ?? "").trim();
    const displayName = String(formData.get("displayName") ?? "").trim();
    const password = String(formData.get("password") ?? "");

    try {
      const user = await api.register({ username, displayName, password });
      setSession({
        username,
        password,
        displayName: user.displayName,
      });
      router.push("/address-books");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not create the account");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <h1 className="govuk-heading-l">Create account</h1>
        <ErrorSummary message={error} />
        <form onSubmit={handleSubmit}>
          <TextInput id="username" name="username" label="Username" required autoComplete="username" />
          <TextInput id="displayName" name="displayName" label="Display name" autoComplete="name" />
          <TextInput
            id="password"
            name="password"
            label="Password"
            type="password"
            hint="Use at least 8 characters."
            required
            autoComplete="new-password"
          />
          <button className="govuk-button" type="submit" disabled={submitting}>
            {submitting ? "Creating account" : "Create account"}
          </button>
        </form>
        <p className="govuk-body">
          Already registered? <Link href="/login">Sign in</Link>.
        </p>
      </div>
    </div>
  );
}
