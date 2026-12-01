import { ApiError } from "@/lib/api";

// O sinal cai dentro do mercado: cada mudança entra na fila antes do envio. No servidor, repetir uma operação não muda nada.
export type TripOperation =
  | { kind: "check"; itemId: string }
  | { kind: "uncheck"; itemId: string }
  | {
      kind: "purchase";
      purchaseId: string;
      storeId: string;
      items: Array<{ itemId: string }>;
    };

interface QueueStorage {
  getItem(key: string): string | null;
  setItem(key: string, value: string): void;
}

interface QueueStore {
  load(): TripOperation[];
  save(queue: TripOperation[]): void;
}

type FlushOutcome = { sent: number; dropped: TripOperation[]; waiting: number };

export function listQueue(listId: string, storage: QueueStorage = safeStorage()): QueueStore {
  const key = `gomo:trip-queue:${listId}`;
  return {
    load() {
      try {
        const stored = JSON.parse(storage.getItem(key) ?? "[]") as unknown;
        return Array.isArray(stored) ? (stored as TripOperation[]) : [];
      } catch {
        return [];
      }
    },
    save(queue) {
      try {
        storage.setItem(key, JSON.stringify(queue));
      } catch {
        // Sem localStorage, a fila dura só enquanto a página está aberta.
      }
    },
  };
}

// Marcar e desmarcar o mesmo item se anulam, menos nas primeiras `inFlight` operações, que já estão sendo enviadas.
export function enqueue(queue: TripOperation[], operation: TripOperation, inFlight = 0): TripOperation[] {
  if (operation.kind === "check" || operation.kind === "uncheck") {
    const last = lastCheckOf(queue, operation.itemId);
    if (last >= inFlight && queue[last].kind === operation.kind) return queue;
    if (last >= inFlight) return [...queue.slice(0, last), ...queue.slice(last + 1)];
  }
  return [...queue, operation];
}

// Um 4xx não muda se for reenviado; sem resposta ou com erro do servidor, vale tentar de novo.
function isRetryable(error: unknown) {
  return !(error instanceof ApiError) || error.status === 0 || error.status >= 500;
}

// Para na primeira falha temporária, para a compra nunca chegar ao servidor antes das marcações feitas antes dela.
export async function flushQueue(
  store: QueueStore,
  send: (operation: TripOperation) => Promise<unknown>,
): Promise<FlushOutcome> {
  const dropped: TripOperation[] = [];
  let sent = 0;
  for (;;) {
    const [head] = store.load();
    if (!head) return { sent, dropped, waiting: 0 };
    try {
      await send(head);
      sent++;
    } catch (error) {
      if (isRetryable(error)) return { sent, dropped, waiting: store.load().length };
      dropped.push(head);
    }
    // A operação em envio continua em primeiro: o enqueue nunca mexe nela.
    store.save(store.load().slice(1));
  }
}

export function pendingCheck(queue: TripOperation[], itemId: string): boolean | null {
  const last = lastCheckOf(queue, itemId);
  return last < 0 ? null : queue[last].kind === "check";
}

function lastCheckOf(queue: TripOperation[], itemId: string) {
  for (let index = queue.length - 1; index >= 0; index--) {
    const operation = queue[index];
    if ((operation.kind === "check" || operation.kind === "uncheck") && operation.itemId === itemId) return index;
  }
  return -1;
}

function safeStorage(): QueueStorage {
  try {
    return window.localStorage;
  } catch {
    const memory = new Map<string, string>();
    return { getItem: (name) => memory.get(name) ?? null, setItem: (name, value) => void memory.set(name, value) };
  }
}
