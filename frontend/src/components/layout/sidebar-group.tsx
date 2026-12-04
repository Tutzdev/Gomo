import * as DropdownMenu from "@radix-ui/react-dropdown-menu";
import { ChevronDown } from "lucide-react";
import { useId, useState } from "react";
import { NavLink, useLocation } from "react-router-dom";
import {
  isGroupActive,
  isNavigationActive,
  type NavigationGroup,
  type NavigationItem,
} from "@/components/layout/navigation";
import { SidebarHint } from "@/components/layout/sidebar-hint";
import {
  SIDEBAR_MENU_LABEL,
  SIDEBAR_POPOVER,
  sidebarMenuItemClass,
  sidebarRowClass,
  sidebarSubitemClass,
} from "@/components/layout/sidebar-styles";
import { useMenuTriggerHint } from "@/components/layout/use-menu-trigger-hint";
import { cn } from "@/lib/cn";

interface SidebarGroupProps {
  group: NavigationGroup;
  open: boolean;
  onToggle: () => void;
  onNavigate?: () => void;
}

export function SidebarGroup({ group, open, onToggle, onNavigate }: SidebarGroupProps) {
  const { pathname } = useLocation();
  const panelId = useId();
  const Icon = group.icon;
  const containsCurrentPage = isGroupActive(group, pathname);

  return (
    <>
      <button
        type="button"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={onToggle}
        className={sidebarRowClass(open ? "open" : "idle", false)}
      >
        <Icon className="size-5 shrink-0" aria-hidden />
        <span className="min-w-0 flex-1 truncate text-left">{group.label}</span>
        {containsCurrentPage ? <CurrentPageDot /> : null}
        <ChevronDown
          className={cn("size-4 shrink-0 transition-transform duration-200 motion-reduce:transition-none", open && "rotate-180")}
          aria-hidden
        />
      </button>

      <div
        id={panelId}
        inert={!open}
        className={cn(
          "grid transition-[grid-template-rows] duration-200 ease-out motion-reduce:transition-none",
          open ? "grid-rows-[1fr]" : "grid-rows-[0fr]",
        )}
      >
        <div className="min-h-0 overflow-hidden">
          <ul className="space-y-0.5 py-1 pl-6 pr-1">
            {group.children.map((item) => (
              <li key={item.to}>
                <SidebarSubitem item={item} active={isNavigationActive(item, pathname)} onNavigate={onNavigate} />
              </li>
            ))}
          </ul>
        </div>
      </div>
    </>
  );
}

interface SidebarFlyoutGroupProps {
  group: NavigationGroup;
  onNavigate?: () => void;
}

export function SidebarFlyoutGroup({ group, onNavigate }: SidebarFlyoutGroupProps) {
  const { pathname } = useLocation();
  const [open, setOpen] = useState(false);
  const hint = useMenuTriggerHint();
  const Icon = group.icon;
  const containsCurrentPage = isGroupActive(group, pathname);

  return (
    <DropdownMenu.Root open={open} onOpenChange={setOpen} modal={false}>
      <SidebarHint label={group.label} enabled suppressed={open}>
        <DropdownMenu.Trigger asChild>
          <button
            type="button"
            onFocus={hint.onTriggerFocus}
            className={sidebarRowClass(containsCurrentPage ? "active" : open ? "open" : "idle", true)}
          >
            <Icon className="size-5 shrink-0" aria-hidden />
            <span className="sr-only">{group.label}</span>
          </button>
        </DropdownMenu.Trigger>
      </SidebarHint>

      <DropdownMenu.Portal>
        <DropdownMenu.Content
          side="right"
          align="start"
          sideOffset={14}
          collisionPadding={12}
          onCloseAutoFocus={hint.onCloseAutoFocus}
          className={cn(SIDEBAR_POPOVER, "w-60")}
        >
          <DropdownMenu.Label className={SIDEBAR_MENU_LABEL}>{group.label}</DropdownMenu.Label>
          {group.children.map((item) => {
            const ItemIcon = item.icon;
            const active = isNavigationActive(item, pathname);

            return (
              <DropdownMenu.Item key={item.to} asChild>
                <NavLink
                  to={item.to}
                  onClick={onNavigate}
                  aria-current={active ? "page" : undefined}
                  className={sidebarMenuItemClass(active)}
                >
                  <ItemIcon className="size-4 shrink-0" strokeWidth={1.75} aria-hidden />
                  <span className="min-w-0 truncate">{item.label}</span>
                </NavLink>
              </DropdownMenu.Item>
            );
          })}
        </DropdownMenu.Content>
      </DropdownMenu.Portal>
    </DropdownMenu.Root>
  );
}

interface SidebarSubitemProps {
  item: NavigationItem;
  active: boolean;
  onNavigate?: () => void;
}

function SidebarSubitem({ item, active, onNavigate }: SidebarSubitemProps) {
  const Icon = item.icon;

  return (
    <NavLink
      to={item.to}
      onClick={onNavigate}
      aria-current={active ? "page" : undefined}
      className={sidebarSubitemClass(active)}
    >
      <Icon className="size-4 shrink-0" strokeWidth={1.75} aria-hidden />
      <span className="min-w-0 truncate">{item.label}</span>
    </NavLink>
  );
}

function CurrentPageDot() {
  return (
    <>
      <span className="size-1.5 shrink-0 rounded-full bg-white" aria-hidden />
      <span className="sr-only">(você está aqui)</span>
    </>
  );
}
