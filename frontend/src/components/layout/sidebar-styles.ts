import { cn } from "@/lib/cn";

export type SidebarRowState = "idle" | "open" | "active";

const FOCUS_RING =
  "focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white focus-visible:ring-offset-2 focus-visible:ring-offset-sidebar";

const ROW_STATES: Record<SidebarRowState, string> = {
  idle: "text-white/92 hover:bg-white/10 hover:text-white",
  open: "bg-white/10 text-white",
  active: "bg-white text-sidebar",
};

export const SIDEBAR_POPOVER =
  "sidebar-popover z-[60] rounded-xl border border-white/15 bg-sidebar-raised p-1.5 text-white shadow-xl shadow-black/30 focus:outline-none";

export function sidebarRowClass(state: SidebarRowState, collapsed: boolean) {
  return cn(
    "dashboard-nav-action flex min-h-11 w-full items-center rounded-lg text-sm font-semibold",
    FOCUS_RING,
    collapsed ? "justify-center" : "gap-3 px-3",
    ROW_STATES[state],
  );
}

export function sidebarSubitemClass(active: boolean) {
  return cn(
    "dashboard-nav-action flex min-h-10 w-full items-center gap-2.5 rounded-lg px-3 text-[0.9375rem]",
    FOCUS_RING,
    active ? "bg-white font-semibold text-sidebar" : "font-medium text-white/78 hover:bg-white/10 hover:text-white",
  );
}

const MENU_ITEM =
  "flex min-h-11 w-full cursor-pointer select-none items-center gap-3 rounded-lg px-3 text-sm font-semibold outline-none";

export const SIDEBAR_MENU_LABEL = "truncate px-3 pb-1 pt-1.5 text-xs font-bold uppercase tracking-wide text-white/70";

export const SIDEBAR_LOGOUT_ITEM = cn(
  MENU_ITEM,
  "text-red-300 data-[highlighted]:bg-white/10 data-[highlighted]:text-red-200",
);

export function sidebarMenuItemClass(active: boolean) {
  return cn(
    MENU_ITEM,
    active
      ? "bg-white text-sidebar data-[highlighted]:ring-2 data-[highlighted]:ring-inset data-[highlighted]:ring-sidebar/40"
      : "text-white/92 data-[highlighted]:bg-white/10 data-[highlighted]:text-white",
  );
}
