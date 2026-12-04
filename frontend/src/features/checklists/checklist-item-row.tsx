import { Check, Trash2 } from "lucide-react";
import { cn } from "@/lib/cn";
import type { ChecklistItem } from "@/types/api";
import { QuantityStepper } from "./quantity-stepper";

export function ChecklistItemRow({
  item,
  onToggle,
  onQuantityChange,
  onRemove,
}: {
  item: ChecklistItem;
  onToggle: () => void;
  onQuantityChange: (quantity: number) => void;
  onRemove: () => void;
}) {
  const checked = item.checkedAt !== null;

  return (
    <li className={cn("surface flex items-center gap-3 p-3", checked && "opacity-75")}>
      <button
        type="button"
        role="checkbox"
        aria-checked={checked}
        aria-label={checked ? `Desmarcar ${item.name}` : `Marcar ${item.name}`}
        onClick={onToggle}
        className={cn(
          "grid size-12 shrink-0 place-items-center rounded-xl border-2 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus",
          checked ? "border-success bg-success text-white" : "border-border bg-white text-transparent hover:border-success",
        )}
      >
        <Check className="size-7" aria-hidden />
      </button>

      <div className="flex min-w-0 flex-1 flex-col items-start gap-2 sm:flex-row sm:items-center sm:gap-3">
        <p className={cn("min-w-0 break-words font-semibold leading-snug sm:flex-1", checked && "line-through")}>
          {item.name}
        </p>

        {checked ? (
          <span className="shrink-0 text-sm font-semibold text-muted tabular-nums">{item.quantity} un.</span>
        ) : (
          <QuantityStepper value={item.quantity} onChange={onQuantityChange} itemName={item.name} />
        )}
      </div>

      <button type="button" className="icon-button shrink-0" aria-label={`Remover ${item.name}`} onClick={onRemove}>
        <Trash2 className="size-4" aria-hidden />
      </button>
    </li>
  );
}
