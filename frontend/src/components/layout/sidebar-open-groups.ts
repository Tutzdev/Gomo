import { useEffect, useSyncExternalStore } from "react";
import { activeGroupId } from "@/components/layout/navigation";

const OPEN_GROUPS_KEY = "gomo.sidebar-open-groups";

const listeners = new Set<() => void>();

let openGroups: readonly string[] | null = null;

export function useOpenGroups(pathname: string) {
  const groups = useSyncExternalStore(subscribe, snapshot);

  useEffect(() => {
    const active = activeGroupId(pathname);

    if (active) {openGroup(active);}
  }, [pathname]);

  return {
    isOpen: (id: string) => groups.includes(id),
    toggle: toggleGroup,
  };
}

export function parseOpenGroups(raw: string | null): string[] {
  if (!raw) {return [];}

  try {
    const parsed: unknown = JSON.parse(raw);

    return Array.isArray(parsed) ? parsed.filter((id): id is string => typeof id === "string") : [];
  } catch {
    return [];
  }
}

function openGroup(id: string) {
  if (snapshot().includes(id)) {return;}

  save([...snapshot(), id]);
}

function toggleGroup(id: string) {
  const current = snapshot();

  save(current.includes(id) ? current.filter((open) => open !== id) : [...current, id]);
}

function subscribe(listener: () => void) {
  listeners.add(listener);

  return () => {
    listeners.delete(listener);
  };
}

function snapshot() {
  openGroups ??= readStoredGroups();

  return openGroups;
}

function save(next: readonly string[]) {
  openGroups = next;

  try {
    window.localStorage.setItem(OPEN_GROUPS_KEY, JSON.stringify(next));
  } catch {
    // Sem localStorage (modo privado), os grupos abertos valem só até fechar a página.
  }

  listeners.forEach((listener) => listener());
}

function readStoredGroups() {
  try {
    return parseOpenGroups(window.localStorage.getItem(OPEN_GROUPS_KEY));
  } catch {
    return [];
  }
}
