import { InlineError } from "@/components/ui/feedback";
import { EMPTY_PRICE_RANGE, type PriceRangeText } from "@/features/catalog/price-range";

interface PriceRangeFilterProps {
  id: string;
  value: PriceRangeText;
  error?: string;
  onChange: (value: PriceRangeText) => void;
}

export function PriceRangeFilter({ id, value, error, onChange }: PriceRangeFilterProps) {
  const filled = Boolean(value.minimum || value.maximum);

  return (
    <div
      role="group"
      aria-labelledby={`${id}-label`}
      aria-describedby={error ? `${id}-error` : undefined}
      className="min-w-0 sm:max-w-sm"
    >
      <div className="mb-1.5 flex items-center justify-between gap-3">
        <p id={`${id}-label`} className="text-sm font-semibold text-foreground">Faixa de preço</p>
        {filled ? (
          <button
            type="button"
            className="-my-3 min-h-11 px-2 text-sm font-semibold text-muted hover:text-foreground focus-visible:outline-2 focus-visible:outline-focus"
            aria-label="Limpar faixa de preço"
            onClick={() => onChange(EMPTY_PRICE_RANGE)}
          >
            Limpar
          </button>
        ) : null}
      </div>
      <div className="flex items-center gap-2">
        <PriceInput
          id={`${id}-min`}
          label="Preço mínimo"
          placeholder="Mínimo"
          value={value.minimum}
          invalid={Boolean(error)}
          onChange={(minimum) => onChange({ ...value, minimum })}
        />
        <span className="text-sm text-muted" aria-hidden>até</span>
        <PriceInput
          id={`${id}-max`}
          label="Preço máximo"
          placeholder="Máximo"
          value={value.maximum}
          invalid={Boolean(error)}
          onChange={(maximum) => onChange({ ...value, maximum })}
        />
      </div>
      <InlineError id={`${id}-error`}>{error}</InlineError>
    </div>
  );
}

interface PriceInputProps {
  id: string;
  label: string;
  placeholder: string;
  value: string;
  invalid: boolean;
  onChange: (value: string) => void;
}

function PriceInput({ id, label, placeholder, value, invalid, onChange }: PriceInputProps) {
  return (
    <div className="relative min-w-0 flex-1">
      <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-sm text-muted" aria-hidden>R$</span>
      <input
        id={id}
        type="text"
        inputMode="decimal"
        autoComplete="off"
        maxLength={12}
        aria-label={label}
        aria-invalid={invalid}
        placeholder={placeholder}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        className="field-control tabular-nums"
        style={{ paddingLeft: "2.5rem" }}
      />
    </div>
  );
}
