import { ChevronLeft, ChevronRight, Headset, LogIn, LogOut, X } from "lucide-react";
import { NavLink, useLocation } from "react-router-dom";
import { BrandLogo } from "@/components/brand-logo";
import { isNavigationActive, visibleNavigation } from "@/components/layout/navigation";
import { SUPPORT_WHATSAPP_NUMBER, SUPPORT_WHATSAPP_URL } from "@/components/layout/support";
import { cn } from "@/lib/cn";
import type { UserRole } from "@/types/api";

interface DashboardSidebarProps {
  collapsed: boolean;
  /** `null` for a visitor, who sees only the open pages. */
  role: UserRole | null;
  /** Where a visitor returns after signing in. */
  returnPath: string;
  /** Desktop: shrinks the bar to icons. */
  onToggle?: () => void;
  /** Drawer on smaller screens: closes it. */
  onClose?: () => void;
  onNavigate?: () => void;
  onLogout: () => void;
}

/** The red bar of the signed-in area: fixed on a computer, a drawer opened by the menu button on smaller screens. */
export function DashboardSidebar({
  collapsed,
  role,
  returnPath,
  onToggle,
  onClose,
  onNavigate,
  onLogout,
}: DashboardSidebarProps) {
  const { pathname } = useLocation();
  const items = visibleNavigation(role);
  const actionClass = cn(
    "dashboard-nav-action flex min-h-11 w-full items-center gap-3 rounded-lg px-3 text-sm font-semibold text-white/78 hover:bg-white/10 hover:text-white focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white",
    collapsed && "flex-col justify-center gap-1 px-1 py-2 text-xs",
  );

  return (
    <div className="flex h-full min-h-0 flex-col">
      <div className={cn("flex h-16 shrink-0 items-center border-b border-white/10 px-4 lg:h-18", collapsed ? "justify-center" : "justify-between")}>
        <NavLink
          to={role === null ? "/" : "/app"}
          aria-label="Gomo — início"
          onClick={onNavigate}
          className="rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white"
        >
          <BrandLogo compact={collapsed} className={collapsed ? "" : "h-8 brightness-0 invert"} />
        </NavLink>
        {onClose ? (
          <button type="button" className="sidebar-icon-button" onClick={onClose} aria-label="Fechar menu">
            <X className="size-5" aria-hidden />
          </button>
        ) : !collapsed && onToggle ? (
          <button type="button" className="sidebar-icon-button" onClick={onToggle} aria-label="Diminuir o menu">
            <ChevronLeft className="size-5" aria-hidden />
          </button>
        ) : null}
      </div>

      {collapsed && onToggle ? (
        <button type="button" className="sidebar-icon-button mx-auto mt-3" onClick={onToggle} aria-label="Mostrar o menu completo">
          <ChevronRight className="size-5" aria-hidden />
        </button>
      ) : null}

      <nav aria-label="Navegação principal" className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-3 py-4">
        <ul className="space-y-1">
          {items.map((item) => {
            const Icon = item.icon;
            const active = isNavigationActive(item, pathname);
            return (
              <li key={item.to}>
                <NavLink
                  to={item.to}
                  end={item.to === "/app"}
                  onClick={onNavigate}
                  aria-current={active ? "page" : undefined}
                  className={cn(
                    "dashboard-nav-action flex min-h-11 items-center gap-3 rounded-lg px-3 text-sm font-semibold",
                    "focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white focus-visible:ring-offset-2 focus-visible:ring-offset-sidebar",
                    active ? "bg-white text-sidebar" : "text-white/78 hover:bg-white/10 hover:text-white",
                    collapsed && "flex-col justify-center gap-1 px-1 py-2 text-xs leading-tight",
                  )}
                >
                  <Icon className="size-5 shrink-0" aria-hidden />
                  {collapsed ? (
                    <>
                      <span aria-hidden>{item.shortLabel ?? item.label}</span>
                      <span className="sr-only">{item.label}</span>
                    </>
                  ) : (
                    <span>{item.label}</span>
                  )}
                </NavLink>
              </li>
            );
          })}
        </ul>
      </nav>

      <div className="shrink-0 border-t border-white/10 px-3 py-4">
        <a
          href={SUPPORT_WHATSAPP_URL}
          target="_blank"
          rel="noopener noreferrer"
          onClick={onNavigate}
          className={cn(
            "dashboard-nav-action flex min-h-11 w-full items-center gap-3 rounded-lg bg-white/10 px-3 text-sm font-semibold text-white hover:bg-white/15 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white",
            collapsed && "flex-col justify-center gap-1 px-1 py-2 text-xs",
          )}
          aria-label={`Suporte no WhatsApp: ${SUPPORT_WHATSAPP_NUMBER}`}
          title={`Suporte no WhatsApp: ${SUPPORT_WHATSAPP_NUMBER}`}
        >
          <Headset className="size-5 shrink-0" aria-hidden />
          <span>Suporte</span>
        </a>
      </div>

      <div className="shrink-0 border-t border-white/10 p-3 pb-[calc(0.75rem+env(safe-area-inset-bottom))]">
        {role === null ? (
          <NavLink to={`/entrar?depois=${returnPath}`} onClick={onNavigate} className={actionClass}>
            <LogIn className="size-5 shrink-0" aria-hidden />
            {collapsed ? <span>Entrar</span> : <span>Entrar ou criar conta</span>}
          </NavLink>
        ) : (
          <button type="button" onClick={onLogout} className={actionClass}>
            <LogOut className="size-5 shrink-0" aria-hidden />
            <span>Sair</span>
          </button>
        )}
      </div>
    </div>
  );
}
