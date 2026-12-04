import { Minus, Plus } from "lucide-react";

const MIN_QUANTITY = 1;
const MAX_QUANTITY = 999;

export function QuantityStepper({
  value,
  onChange,
  itemName,
}: {
  value: number;
  onChange: (value: number) => void;
  itemName?: string;
}) {
  const of = itemName ? ` de ${itemName}` : "";

  return (
    <div className="inline-flex shrink-0 items-center rounded-lg border border-border-strong bg-white" role="group" aria-label={`Quantidade${of}`}>
      <button
        type="button"
        className="grid size-11 place-items-center rounded-l-lg text-muted hover:bg-surface-strong hover:text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus disabled:opacity-40"
        aria-label={`Diminuir a quantidade${of}`}
        disabled={value <= MIN_QUANTITY}
        onClick={() => onChange(value - 1)}
      >
        <Minus className="size-4" aria-hidden />
      </button>
      <span className="min-w-7 text-center font-bold tabular-nums" aria-live="polite">{value}</span>
      <button
        type="button"
        className="grid size-11 place-items-center rounded-r-lg text-muted hover:bg-surface-strong hover:text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus disabled:opacity-40"
        aria-label={`Aumentar a quantidade${of}`}
        disabled={value >= MAX_QUANTITY}
        onClick={() => onChange(value + 1)}
      >
        <Plus className="size-4" aria-hidden />
      </button>
    </div>
  );
}
