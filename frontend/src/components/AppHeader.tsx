"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const navItems = [
  { href: "/address-books", label: "Operations" },
  { href: "/settings/carddav", label: "Sync settings" },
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
    <header className="govuk-header app-header" role="banner" data-module="govuk-header">
      <div className="govuk-header__container govuk-width-container app-header__container">
        <div className="govuk-header__content app-header__content">
          <Link
            href="/address-books"
            className="govuk-header__link govuk-header__service-name app-header__service-name"
          >
            CardDAV4J
          </Link>
          <nav aria-label="Primary navigation" className="app-header__nav">
            <ul className="govuk-header__navigation app-header__navigation" id="navigation">
              {navItems.map((item) => {
                const active = isActive(pathname, item.href);

                return (
                  <li
                    className={`govuk-header__navigation-item${
                      active ? " govuk-header__navigation-item--active" : ""
                    }`}
                    key={item.href}
                  >
                    <Link
                      className="govuk-header__link"
                      href={item.href}
                      aria-current={active ? "page" : undefined}
                    >
                      {item.label}
                    </Link>
                  </li>
                );
              })}
            </ul>
          </nav>
        </div>
      </div>
    </header>
  );
}
