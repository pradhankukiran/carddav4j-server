"use client";

import { useEffect, useState } from "react";
import type { Session } from "@/lib/api";
import { clearSession, readSession, writeSession } from "@/lib/session";

export function useSession() {
  const [session, setSessionState] = useState<Session | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    queueMicrotask(() => {
      setSessionState(readSession());
      setReady(true);
    });
  }, []);

  function setSession(nextSession: Session) {
    writeSession(nextSession);
    setSessionState(nextSession);
  }

  function signOut() {
    clearSession();
    setSessionState(null);
  }

  return {
    ready,
    session,
    setSession,
    signOut,
  };
}
