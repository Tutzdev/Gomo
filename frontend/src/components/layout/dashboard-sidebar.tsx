import * as Tooltip from "@radix-ui/react-tooltip";
import { ChevronLeft, ChevronRight, LogIn, X } from "lucide-react";
import { NavLink, useLocation } from "react-router-dom";
import { BrandLogo } from "@/components/brand-logo";
import {
  isNavigationActive,
  isNavigationGroup,
  visibleSidebar,
  type NavigationItem,
} from "@/components/layout/navigation";
import { SidebarFlyoutGroup, SidebarGroup } from "@/components/layout/sidebar-group";
import { SidebarHint } from "@/components/layout/sidebar-hint";
import { useOpenGroups } from "@/components/layout/sidebar-open-groups";
import { sidebarRowClass } from "@/components/layout/sidebar-styles";
import { SidebarUserMenu } from "@/components/layout/sidebar-user-menu";
import { SUPPORT_WHATSAPP_NUMBER, SUPPORT_WHATSAPP_URL } from "@/components/layout/support";
import { WhatsAppIcon } from "@/components/ui/whatsapp-icon";
import { cn } from "@/lib/cn";
import type { User } from "@/types/api";

interface DashboardSidebarProps {
  collapsed: boolean;
  user: User | null;
  returnPath: string;
  onToggle?: () => void;
  onClose?: () => void;
  onNavigate?: () => void;
  onLogout: () => void;
}

export function DashboardSidebar({
  collapsed,
  user,
  returnPath,
  onToggle,
  onClose,
  onNavigate,
  onLogout,
}: DashboardSidebarProps) {
  const { pathname } = useLocation();
  const groups = useOpenGroups(pathname);
  const entries = visibleSidebar(user?.role ?? null);

  return (
    <Tooltip.Provider delayDuration={200} skipDelayDuration={300} disableHoverableContent>
      <div className="flex h-full min-h-0 flex-col">
        <div className={cn("flex h-16 shrink-0 items-center border-b border-white/10 px-4 lg:h-18", collapsed ? "justify-center" : "justify-between")}>
          <NavLink
            to={user === null ? "/" : "/app"}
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
            {entries.map((entry) => {
              if (!isNavigationGroup(entry)) {
                return (
                  <li key={entry.to}>
                    <SidebarLink item={entry} collapsed={collapsed} onNavigate={onNavigate} />
                  </li>
                );
              }

              return (
                <li key={entry.id}>
                  {collapsed ? (
                    <SidebarFlyoutGroup group={entry} onNavigate={onNavigate} />
                  ) : (
                    <SidebarGroup
                      group={entry}
                      open={groups.isOpen(entry.id)}
                      onToggle={() => groups.toggle(entry.id)}
                      onNavigate={onNavigate}
                    />
                  )}
                </li>
              );
            })}
          </ul>
        </nav>

        <div className="shrink-0 px-3 pb-3">
          <SidebarHint label="Suporte no WhatsApp" enabled={collapsed}>
            <a
              href={SUPPORT_WHATSAPP_URL}
              target="_blank"
              rel="noopener noreferrer"
              onClick={onNavigate}
              className={sidebarRowClass("idle", collapsed)}
              aria-label={`Suporte no WhatsApp: ${SUPPORT_WHATSAPP_NUMBER}`}
              title={collapsed ? undefined : `Suporte no WhatsApp: ${SUPPORT_WHATSAPP_NUMBER}`}
            >
              <WhatsAppIcon className="shrink-0" />
              {collapsed ? null : <span>Suporte</span>}
            </a>
          </SidebarHint>
        </div>

        <div className="shrink-0 border-t border-white/10 p-3 pb-[calc(0.75rem+env(safe-area-inset-bottom))]">
          {user ? (
            <SidebarUserMenu
              user={user}
              collapsed={collapsed}
              onNavigate={onNavigate}
              onLogout={onLogout}
            />
          ) : (
            <SidebarHint label="Entrar ou criar conta" enabled={collapsed}>
              <NavLink
                to={`/entrar?depois=${returnPath}`}
                onClick={onNavigate}
                className={sidebarRowClass("idle", collapsed)}
              >
                <LogIn className="size-5 shrink-0" aria-hidden />
                <span className={collapsed ? "sr-only" : undefined}>Entrar ou criar conta</span>
              </NavLink>
            </SidebarHint>
          )}
        </div>
      </div>
    </Tooltip.Provider>
  );
}

interface SidebarLinkProps {
  item: NavigationItem;
  collapsed: boolean;
  onNavigate?: () => void;
}

function SidebarLink({ item, collapsed, onNavigate }: SidebarLinkProps) {
  const { pathname } = useLocation();
  const active = isNavigationActive(item, pathname);
  const Icon = item.icon;

  return (
    <SidebarHint label={item.label} enabled={collapsed}>
      <NavLink
        to={item.to}
        end={item.to === "/app"}
        onClick={onNavigate}
        aria-current={active ? "page" : undefined}
        className={sidebarRowClass(active ? "active" : "idle", collapsed)}
      >
        <Icon className="size-5 shrink-0" aria-hidden />
        <span className={collapsed ? "sr-only" : "min-w-0 truncate"}>{item.label}</span>
      </NavLink>
    </SidebarHint>
  );
}
