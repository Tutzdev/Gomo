import {
  Bell,
  HandCoins,
  House,
  ListChecks,
  PiggyBank,
  Search,
  ShieldCheck,
  ShoppingBasket,
  ShoppingCart,
  Store,
  Tag,
  TrendingDown,
  UserRound,
  type LucideIcon,
} from "lucide-react";
import type { UserRole } from "@/types/api";

export type NavigationItem = {
  label: string;
  shortLabel?: string;
  to: string;
  icon: LucideIcon;
  alsoActiveOn?: string[];
  admin?: boolean;
  open?: boolean;
};

export type NavigationGroup = {
  id: string;
  label: string;
  icon: LucideIcon;
  children: NavigationItem[];
};

export type SidebarEntry = NavigationItem | NavigationGroup;

export const sidebarNavigation: SidebarEntry[] = [
  { label: "Início", to: "/app", icon: House },
  {
    id: "compras",
    label: "Compras",
    icon: ShoppingCart,
    children: [
      { label: "Buscar preços", shortLabel: "Buscar", to: "/app/produtos", icon: Search, alsoActiveOn: ["/app/comparar"], open: true },
      { label: "Minhas listas", shortLabel: "Listas", to: "/app/listas", icon: ListChecks },
      { label: "Minhas compras", shortLabel: "Compras", to: "/app/compras", icon: ShoppingBasket },
      { label: "Supermercados", shortLabel: "Mercados", to: "/app/supermercados", icon: Store, open: true },
    ],
  },
  {
    id: "economia",
    label: "Economia",
    icon: HandCoins,
    children: [
      { label: "Ofertas da semana", shortLabel: "Ofertas", to: "/app/ofertas", icon: Tag, open: true },
      { label: "Alertas de preço", shortLabel: "Alertas", to: "/app/alertas", icon: TrendingDown },
      { label: "Minha economia", shortLabel: "Economia", to: "/app/economia", icon: PiggyBank },
    ],
  },
];

export const userMenuNavigation: NavigationItem[] = [
  { label: "Perfil", to: "/app/perfil", icon: UserRound },
  { label: "Administração", shortLabel: "Admin", to: "/app/admin", icon: ShieldCheck, admin: true },
];

export const navigation: NavigationItem[] = [
  ...sidebarNavigation.flatMap((entry) => (isNavigationGroup(entry) ? entry.children : [entry])),
  ...userMenuNavigation,
];

export const notificationsItem: NavigationItem = { label: "Notificações", to: "/app/notificacoes", icon: Bell };

export function isNavigationGroup(entry: SidebarEntry): entry is NavigationGroup {
  return "children" in entry;
}

export function visibleNavigation(role: UserRole | null) {
  return navigation.filter((item) => isVisibleTo(item, role));
}

export function visibleSidebar(role: UserRole | null): SidebarEntry[] {
  return sidebarNavigation.flatMap<SidebarEntry>((entry) => {
    if (!isNavigationGroup(entry)) {return isVisibleTo(entry, role) ? [entry] : [];}

    const children = entry.children.filter((item) => isVisibleTo(item, role));

    return children.length === 0 ? [] : [{ ...entry, children }];
  });
}

export function visibleUserMenu(role: UserRole | null) {
  return userMenuNavigation.filter((item) => isVisibleTo(item, role));
}

export function isNavigationActive(item: NavigationItem, pathname: string) {
  if (item.to === "/app") {return pathname === "/app";}

  return (
    pathname === item.to ||
    pathname.startsWith(`${item.to}/`) ||
    (item.alsoActiveOn?.some((path) => pathname.startsWith(path)) ?? false)
  );
}

export function isGroupActive(group: NavigationGroup, pathname: string) {
  return group.children.some((item) => isNavigationActive(item, pathname));
}

export function activeGroupId(pathname: string) {
  return sidebarNavigation
    .filter(isNavigationGroup)
    .find((group) => isGroupActive(group, pathname))
    ?.id;
}

function isVisibleTo(item: NavigationItem, role: UserRole | null) {
  if (role === null) {return item.open === true;}

  return !item.admin || role === "ADMIN";
}
