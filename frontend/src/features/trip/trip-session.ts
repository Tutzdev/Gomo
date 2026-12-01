import type { Trip } from "@/types/api";

// Guarda o que já foi registrado, para um segundo toque em "Terminei a compra" não registrar de novo.
export interface TripSession {
  boughtHere: string[];
  recorded: string[];
}

export const EMPTY_SESSION: TripSession = { boughtHere: [], recorded: [] };

const sessionKey = (listId: string, storeId: string) => `gomo:trip-session:${listId}:${storeId}`;
const snapshotKey = (listId: string, storeId: string) => `gomo:trip-snapshot:${listId}:${storeId}`;

export function loadSession(listId: string, storeId: string): TripSession {
  try {
    const stored = JSON.parse(localStorage.getItem(sessionKey(listId, storeId)) ?? "null") as Partial<TripSession> | null;
    return {
      boughtHere: Array.isArray(stored?.boughtHere) ? stored.boughtHere : [],
      recorded: Array.isArray(stored?.recorded) ? stored.recorded : [],
    };
  } catch {
    return EMPTY_SESSION;
  }
}

export function saveSession(listId: string, storeId: string, session: TripSession) {
  try {
    localStorage.setItem(sessionKey(listId, storeId), JSON.stringify(session));
  } catch {
    // Sem localStorage, a compra é lembrada só enquanto a página está aberta.
  }
}

export function clearSession(listId: string, storeId: string) {
  try {
    localStorage.removeItem(sessionKey(listId, storeId));
  } catch {
    // Sem localStorage, não há nada para apagar.
  }
}

export function loadSnapshot(listId: string, storeId: string): Trip | undefined {
  try {
    return (JSON.parse(localStorage.getItem(snapshotKey(listId, storeId)) ?? "null") as Trip | null) ?? undefined;
  } catch {
    return undefined;
  }
}

export function saveSnapshot(trip: Trip) {
  try {
    localStorage.setItem(snapshotKey(trip.listId, trip.storeId), JSON.stringify(trip));
  } catch {
    // A cópia local é só uma conveniência.
  }
}
