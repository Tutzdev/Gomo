import * as DropdownMenu from "@radix-ui/react-dropdown-menu";
import { ChevronUp, LogOut } from "lucide-react";
import { useState } from "react";
import { NavLink, useLocation } from "react-router-dom";
import { isNavigationActive, visibleUserMenu } from "@/components/layout/navigation";
import { SidebarHint } from "@/components/layout/sidebar-hint";
import {
  SIDEBAR_LOGOUT_ITEM,
  SIDEBAR_MENU_LABEL,
  SIDEBAR_POPOVER,
  sidebarMenuItemClass,
  sidebarRowClass,
} from "@/components/layout/sidebar-styles";
import { useMenuTriggerHint } from "@/components/layout/use-menu-trigger-hint";
import { UserAvatar } from "@/components/ui/user-avatar";
import { cn } from "@/lib/cn";
import type { User } from "@/types/api";

interface SidebarUserMenuProps {
  user: User;
  collapsed: boolean;
  onNavigate?: () => void;
  onLogout: () => void;
}

export function SidebarUserMenu({ user, collapsed, onNavigate, onLogout }: SidebarUserMenuProps) {
  const { pathname } = useLocation();
  const [open, setOpen] = useState(false);
  const hint = useMenuTriggerHint();
  const items = visibleUserMenu(user.role);
  const onAccountPage = items.some((item) => isNavigationActive(item, pathname));

  return (
    <DropdownMenu.Root open={open} onOpenChange={setOpen}>
      <SidebarHint label={user.name} enabled={collapsed} suppressed={open}>
        <DropdownMenu.Trigger asChild>
          <button
            type="button"
            aria-label={`Menu da conta de ${user.name}`}
            onFocus={hint.onTriggerFocus}
            className={cn("group", sidebarRowClass(open || onAccountPage ? "open" : "idle", collapsed))}
          >
            <UserAvatar
              pictureUrl={user.pictureUrl}
              name={user.name}
              tone="sidebar"
              className="size-8"
            />
            {collapsed ? null : (
              <>
                <span className="min-w-0 flex-1 truncate text-left font-medium text-white/80 group-hover:text-white">
                  {user.name}
                </span>
                <ChevronUp
                  className={cn("size-4 shrink-0 transition-transform duration-200 motion-reduce:transition-none", open && "rotate-180")}
                  aria-hidden
                />
              </>
            )}
          </button>
        </DropdownMenu.Trigger>
      </SidebarHint>

      <DropdownMenu.Portal>
        <DropdownMenu.Content
          side={collapsed ? "right" : "top"}
          align={collapsed ? "end" : "start"}
          sideOffset={collapsed ? 14 : 8}
          collisionPadding={12}
          onCloseAutoFocus={hint.onCloseAutoFocus}
          className={cn(SIDEBAR_POPOVER, collapsed ? "w-60" : "w-[var(--radix-dropdown-menu-trigger-width)]")}
        >
          {collapsed ? <DropdownMenu.Label className={SIDEBAR_MENU_LABEL}>{user.name}</DropdownMenu.Label> : null}

          {items.map((item) => {
            const Icon = item.icon;
            const active = isNavigationActive(item, pathname);

            return (
              <DropdownMenu.Item key={item.to} asChild>
                <NavLink
                  to={item.to}
                  onClick={onNavigate}
                  aria-current={active ? "page" : undefined}
                  className={sidebarMenuItemClass(active)}
                >
                  <Icon className="size-5 shrink-0" aria-hidden />
                  <span className="min-w-0 truncate">{item.label}</span>
                </NavLink>
              </DropdownMenu.Item>
            );
          })}

          <DropdownMenu.Separator className="mx-1 my-1.5 h-px bg-white/15" />

          <DropdownMenu.Item onSelect={onLogout} className={SIDEBAR_LOGOUT_ITEM}>
            <LogOut className="size-5 shrink-0" aria-hidden />
            Sair
          </DropdownMenu.Item>
        </DropdownMenu.Content>
      </DropdownMenu.Portal>
    </DropdownMenu.Root>
  );
}
