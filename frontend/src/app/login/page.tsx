"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import { TextInput } from "@/components/FormFields";
import { ErrorSummary } from "@/components/PageFeedback";
import { api } from "@/lib/api";
import { useSession } from "@/lib/useSession";

export default function LoginPage() {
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
    const password = String(formData.get("password") ?? "");

    try {
      const user = await api.login({ username, password });
      setSession({
        username,
        password,
        displayName: user.displayName,
      });
      router.push("/address-books");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Could not sign in");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="govuk-grid-row">
      <div className="govuk-grid-column-two-thirds">
        <h1 className="govuk-heading-l">Sign in</h1>
        <ErrorSummary message={error} />
        <form onSubmit={handleSubmit}>
          <TextInput id="username" name="username" label="Username" required autoComplete="username" />
          <TextInput
            id="password"
            name="password"
            label="Password"
            type="password"
            required
            autoComplete="current-password"
          />
          <button className="govuk-button" type="submit" disabled={submitting}>
            {submitting ? "Signing in" : "Sign in"}
          </button>
        </form>
        <p className="govuk-body">
          No account yet? <Link href="/register">Create one</Link>.
        </p>
      </div>
    </div>
  );
}
