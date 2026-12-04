import * as Tooltip from "@radix-ui/react-tooltip";
import { useState, type ReactNode } from "react";

interface SidebarHintProps {
  label: string;
  enabled: boolean;
  suppressed?: boolean;
  children: ReactNode;
}

export function SidebarHint({ label, enabled, suppressed = false, children }: SidebarHintProps) {
  const [open, setOpen] = useState(false);

  if (!enabled) {return children;}

  return (
    <Tooltip.Root open={open && !suppressed} onOpenChange={setOpen}>
      <Tooltip.Trigger asChild>{children}</Tooltip.Trigger>
      <Tooltip.Portal>
        <Tooltip.Content
          side="right"
          sideOffset={14}
          className="sidebar-popover z-[60] rounded-lg border border-white/15 bg-sidebar-raised px-3 py-1.5 text-sm font-semibold text-white shadow-lg shadow-black/30"
        >
          {label}
        </Tooltip.Content>
      </Tooltip.Portal>
    </Tooltip.Root>
  );
}
