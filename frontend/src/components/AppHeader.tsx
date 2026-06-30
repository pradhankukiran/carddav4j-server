"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const navItems = [
  { href: "/address-books", label: "Address books" },
  { href: "/settings/carddav", label: "CardDAV settings" },
  { href: "/login", label: "Sign in" },
];

function isActive(pathname: string, href: string) {
  if (href === "/address-books") {
    return pathname === href || pathname.startsWith("/address-books/");
  }

  return pathname === href;
}

export function AppHeader() {
  const pathname = usePathname();

  return (
    <>
      <header className="govuk-header" role="banner" data-module="govuk-header">
        <div className="govuk-header__container govuk-width-container">
          <div className="govuk-header__logo">
            <Link href="/address-books" className="govuk-header__homepage-link">
              <span className="app-header-wordmark">GOV.UK</span>
              <span className="govuk-header__product-name">CardDAV4J</span>
            </Link>
          </div>
        </div>
      </header>

      <section className="govuk-service-navigation" aria-label="Service information" data-module="govuk-service-navigation">
        <div className="govuk-width-container">
          <div className="govuk-service-navigation__container">
            <span className="govuk-service-navigation__service-name">
              <Link href="/address-books" className="govuk-service-navigation__link">
                Address book service
              </Link>
            </span>
            <nav aria-label="Menu" className="govuk-service-navigation__wrapper">
              <ul className="govuk-service-navigation__list" id="navigation">
                {navItems.map((item) => {
                  const active = isActive(pathname, item.href);

                  return (
                    <li
                      className={`govuk-service-navigation__item${
                        active ? " govuk-service-navigation__item--active" : ""
                      }`}
                      key={item.href}
                    >
                      <Link
                        className="govuk-service-navigation__link"
                        href={item.href}
                        aria-current={active ? "page" : undefined}
                      >
                        {active ? (
                          <strong className="govuk-service-navigation__active-fallback">{item.label}</strong>
                        ) : (
                          item.label
                        )}
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </nav>
          </div>
        </div>
      </section>
    </>
  );
}
