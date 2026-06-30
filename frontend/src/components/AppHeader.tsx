import Link from "next/link";

export function AppHeader() {
  return (
    <header className="govuk-header" role="banner" data-module="govuk-header">
      <div className="govuk-header__container govuk-width-container">
        <div className="govuk-header__logo">
          <Link href="/address-books" className="govuk-header__link govuk-header__link--service-name">
            CardDAV4J
          </Link>
        </div>
        <nav aria-label="Main navigation" className="govuk-header__navigation">
          <ul className="govuk-header__navigation-list">
            <li className="govuk-header__navigation-item">
              <Link className="govuk-header__link" href="/address-books">
                Address books
              </Link>
            </li>
            <li className="govuk-header__navigation-item">
              <Link className="govuk-header__link" href="/settings/carddav">
                CardDAV settings
              </Link>
            </li>
            <li className="govuk-header__navigation-item">
              <Link className="govuk-header__link" href="/login">
                Sign in
              </Link>
            </li>
          </ul>
        </nav>
      </div>
    </header>
  );
}
