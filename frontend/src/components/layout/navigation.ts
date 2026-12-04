import {
  Bell,
  House,
  ListChecks,
  PiggyBank,
  Search,
  Settings,
  ShieldCheck,
  ShoppingBasket,
  Store,
  Tag,
  TrendingDown,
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

export const navigation: NavigationItem[] = [
  { label: "Início", to: "/app", icon: House },
  { label: "Buscar preços", shortLabel: "Buscar", to: "/app/produtos", icon: Search, alsoActiveOn: ["/app/comparar"], open: true },
  { label: "Minhas listas", shortLabel: "Listas", to: "/app/listas", icon: ListChecks },
  { label: "Minhas compras", shortLabel: "Compras", to: "/app/compras", icon: ShoppingBasket },
  { label: "Ofertas da semana", shortLabel: "Ofertas", to: "/app/ofertas", icon: Tag, open: true },
  { label: "Alertas de preço", shortLabel: "Alertas", to: "/app/alertas", icon: TrendingDown },
  { label: "Supermercados", shortLabel: "Mercados", to: "/app/supermercados", icon: Store, open: true },
  { label: "Minha economia", shortLabel: "Economia", to: "/app/economia", icon: PiggyBank },
  { label: "Perfil", to: "/app/perfil", icon: Settings },
  { label: "Administração", shortLabel: "Admin", to: "/app/admin", icon: ShieldCheck, admin: true },
];

export const notificationsItem: NavigationItem = { label: "Notificações", to: "/app/notificacoes", icon: Bell };

export function visibleNavigation(role: UserRole | null) {
  return navigation.filter((item) => (role === null ? item.open : !item.admin || role === "ADMIN"));
}

export function isNavigationActive(item: NavigationItem, pathname: string) {
  if (item.to === "/app") return pathname === "/app";
  return (
    pathname === item.to ||
    pathname.startsWith(`${item.to}/`) ||
    (item.alsoActiveOn?.some((path) => pathname.startsWith(path)) ?? false)
  );
}
