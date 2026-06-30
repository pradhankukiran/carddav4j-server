export type Session = {
  username: string;
  password: string;
  displayName?: string | null;
};

export type User = {
  username: string;
  displayName: string | null;
};

export type AddressBook = {
  id: string;
  slug: string;
  displayName: string;
  description: string | null;
  contactCount: number;
  carddavUrl: string;
  updatedAt: string;
};

export type Contact = {
  id: string;
  fullName: string;
  givenName: string | null;
  familyName: string | null;
  emails: string[];
  phones: string[];
  organization: string | null;
  notes: string | null;
  etag: string;
};

export type ContactFields = {
  fullName: string;
  givenName?: string;
  familyName?: string;
  emails?: string[];
  phones?: string[];
  organization?: string;
  notes?: string;
};

export type ImportResult = {
  imported: number;
  skipped: number;
  errors: string[];
};

export class ApiError extends Error {
  constructor(
    message: string,
    readonly status: number,
  ) {
    super(message);
    this.name = "ApiError";
  }
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

function endpoint(path: string) {
  return `${API_BASE_URL}${path}`;
}

function authHeader(session?: Session): Record<string, string> {
  if (!session) {
    return {};
  }

  return {
    Authorization: `Basic ${btoa(`${session.username}:${session.password}`)}`,
  };
}

async function readError(response: Response) {
  const fallback = `Request failed with status ${response.status}`;
  const contentType = response.headers.get("content-type") ?? "";

  if (contentType.includes("application/json")) {
    const body = (await response.json().catch(() => null)) as { message?: string; error?: string } | null;
    return body?.message ?? body?.error ?? fallback;
  }

  const text = await response.text().catch(() => "");
  return text || fallback;
}

async function request<T>(path: string, init: RequestInit = {}, session?: Session): Promise<T> {
  const headers = new Headers(init.headers);
  const bodyIsFormData = init.body instanceof FormData;

  if (!bodyIsFormData && init.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  for (const [name, value] of Object.entries(authHeader(session))) {
    headers.set(name, value);
  }

  const response = await fetch(endpoint(path), {
    ...init,
    headers,
    credentials: "include",
  });

  if (!response.ok) {
    throw new ApiError(await readError(response), response.status);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get("content-type") ?? "";
  if (contentType.includes("application/json")) {
    return (await response.json()) as T;
  }

  return (await response.text()) as T;
}

export const api = {
  baseUrl: API_BASE_URL,

  async register(input: { username: string; displayName?: string; password: string }) {
    return request<User>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(input),
    });
  },

  async login(input: { username: string; password: string }) {
    return request<User>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(input),
    });
  },

  async me(session: Session) {
    return request<User>("/api/me", {}, session);
  },

  async listAddressBooks(session: Session) {
    return request<AddressBook[]>("/api/address-books", {}, session);
  },

  async getAddressBook(session: Session, bookId: string) {
    return request<AddressBook>(`/api/address-books/${encodeURIComponent(bookId)}`, {}, session);
  },

  async createAddressBook(
    session: Session,
    input: { slug?: string; displayName: string; description?: string },
  ) {
    return request<AddressBook>(
      "/api/address-books",
      {
        method: "POST",
        body: JSON.stringify(input),
      },
      session,
    );
  },

  async updateAddressBook(
    session: Session,
    bookId: string,
    input: { displayName?: string; description?: string },
  ) {
    return request<AddressBook>(
      `/api/address-books/${encodeURIComponent(bookId)}`,
      {
        method: "PATCH",
        body: JSON.stringify(input),
      },
      session,
    );
  },

  async deleteAddressBook(session: Session, bookId: string) {
    return request<void>(
      `/api/address-books/${encodeURIComponent(bookId)}`,
      {
        method: "DELETE",
      },
      session,
    );
  },

  async listContacts(session: Session, bookId: string, query?: string) {
    const params = new URLSearchParams();
    if (query) {
      params.set("q", query);
    }

    const search = params.size > 0 ? `?${params.toString()}` : "";
    return request<Contact[]>(
      `/api/address-books/${encodeURIComponent(bookId)}/contacts${search}`,
      {},
      session,
    );
  },

  async getContact(session: Session, bookId: string, contactId: string) {
    return request<Contact>(
      `/api/address-books/${encodeURIComponent(bookId)}/contacts/${encodeURIComponent(contactId)}`,
      {},
      session,
    );
  },

  async createContact(session: Session, bookId: string, input: ContactFields) {
    return request<Contact>(
      `/api/address-books/${encodeURIComponent(bookId)}/contacts`,
      {
        method: "POST",
        body: JSON.stringify(input),
      },
      session,
    );
  },

  async updateContact(session: Session, bookId: string, contactId: string, input: ContactFields) {
    return request<Contact>(
      `/api/address-books/${encodeURIComponent(bookId)}/contacts/${encodeURIComponent(contactId)}`,
      {
        method: "PATCH",
        body: JSON.stringify(input),
      },
      session,
    );
  },

  async deleteContact(session: Session, bookId: string, contactId: string) {
    return request<void>(
      `/api/address-books/${encodeURIComponent(bookId)}/contacts/${encodeURIComponent(contactId)}`,
      {
        method: "DELETE",
      },
      session,
    );
  },

  async importContacts(session: Session, bookId: string, file: File) {
    const formData = new FormData();
    formData.set("file", file);

    return request<ImportResult>(
      `/api/address-books/${encodeURIComponent(bookId)}/import`,
      {
        method: "POST",
        body: formData,
      },
      session,
    );
  },

  async exportContacts(session: Session, bookId: string) {
    const response = await fetch(endpoint(`/api/address-books/${encodeURIComponent(bookId)}/export`), {
      headers: authHeader(session),
      credentials: "include",
    });

    if (!response.ok) {
      throw new ApiError(await readError(response), response.status);
    }

    return response.blob();
  },
};
