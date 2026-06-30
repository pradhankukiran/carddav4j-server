import type { Metadata } from "next";
import { AppHeader } from "@/components/AppHeader";
import "./globals.scss";

export const metadata: Metadata = {
  title: "CardDAV4J",
  description: "A Spring Boot CardDAV address book server demo.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className="govuk-template">
      <body className="govuk-template__body">
        <script
          dangerouslySetInnerHTML={{
            __html: "document.body.className += ' js-enabled';",
          }}
        />
        <a href="#main-content" className="govuk-skip-link" data-module="govuk-skip-link">
          Skip to main content
        </a>
        <AppHeader />
        <div className="govuk-phase-banner govuk-width-container">
          <p className="govuk-phase-banner__content">
            <strong className="govuk-tag govuk-phase-banner__content__tag">Alpha</strong>
            <span className="govuk-phase-banner__text">Private alpha service.</span>
          </p>
        </div>
        <div className="govuk-width-container">
          <main className="govuk-main-wrapper app-main" id="main-content">
            {children}
          </main>
        </div>
      </body>
    </html>
  );
}
