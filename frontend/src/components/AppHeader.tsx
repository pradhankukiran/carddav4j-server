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
    <section className="govuk-service-navigation" aria-label="Service information" data-module="govuk-service-navigation">
      <div className="govuk-width-container">
        <div className="govuk-service-navigation__container">
          <span className="govuk-service-navigation__service-name">
            <Link href="/address-books" className="govuk-service-navigation__link">
              CardDAV4J
            </Link>
          </span>
          <nav aria-label="Primary navigation" className="govuk-service-navigation__wrapper">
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
  );
}
