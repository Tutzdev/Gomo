import { useQuery } from "@tanstack/react-query";
import { Plus } from "lucide-react";
import { useRef, useState, type FormEvent } from "react";
import { InlineError } from "@/components/ui/feedback";
import { NativeButton } from "@/components/ui/native-button";
import { useDebouncedValue } from "@/lib/use-debounced-value";
import { basicItemApi } from "@/services/gomo-api";
import { QuantityStepper } from "./quantity-stepper";

const MIN_SEARCH_LENGTH = 2;
const MAX_SUGGESTIONS = 6;
const SEARCH_DELAY_MS = 250;

type NewItem = { name: string; quantity: number };

export function AddChecklistItem({
  existingNames,
  adding,
  error,
  onAdd,
}: {
  existingNames: string[];
  adding: boolean;
  error: string | null;
  onAdd: (item: NewItem) => Promise<unknown>;
}) {
  const [name, setName] = useState("");
  const [quantity, setQuantity] = useState(1);
  const input = useRef<HTMLInputElement>(null);
  const search = useDebouncedValue(name.trim(), SEARCH_DELAY_MS);
  const suggestions = useQuery({
    queryKey: ["checklist-suggestions", search],
    queryFn: ({ signal }) => basicItemApi.search(search, undefined, signal),
    enabled: search.length >= MIN_SEARCH_LENGTH,
    staleTime: 10 * 60 * 1000,
  });
  const taken = new Set(existingNames.map((existing) => existing.toLocaleLowerCase("pt-BR")));
  const options = (suggestions.data ?? [])
    .map((item) => item.name)
    .filter((option) => !taken.has(option.toLocaleLowerCase("pt-BR")))
    .slice(0, MAX_SUGGESTIONS);
  const showOptions = name.trim().length >= MIN_SEARCH_LENGTH && options.length > 0;

  const add = async (itemName: string) => {
    const trimmed = itemName.trim();
    const typed = name;
    if (!trimmed) return;

    try {
      await onAdd({ name: trimmed, quantity });
      setName((current) => (current === typed ? "" : current));
      setQuantity(1);
      input.current?.focus();
    } catch {
      input.current?.focus();
    }
  };

  const submit = (event: FormEvent) => {
    event.preventDefault();
    void add(name);
  };

  return (
    <form onSubmit={submit} className="surface p-4 sm:p-5" noValidate>
      <label htmlFor="checklist-item-name" className="text-sm font-bold text-foreground">
        Adicionar item
      </label>
      <p id="checklist-item-hint" className="mt-0.5 text-sm text-muted">
        Escreva qualquer produto, de qualquer marca. Não precisa estar no Gomo.
      </p>

      <div className="mt-3 grid gap-2 sm:grid-cols-[1fr_auto_auto] sm:items-center">
        <input
          ref={input}
          id="checklist-item-name"
          className="field-control"
          placeholder="Ex.: arroz, pão francês, detergente"
          autoComplete="off"
          maxLength={120}
          value={name}
          aria-describedby="checklist-item-hint"
          onChange={(event) => setName(event.target.value)}
        />
        <div className="flex items-center gap-2">
          <QuantityStepper value={quantity} onChange={setQuantity} />
          <NativeButton type="submit" className="flex-1 sm:flex-none" loading={adding} disabled={!name.trim()}>
            <Plus className="size-4" aria-hidden />
            Adicionar
          </NativeButton>
        </div>
      </div>

      {showOptions ? (
        <div className="mt-3">
          <p className="text-xs font-semibold text-muted">Sugestões</p>
          <ul className="mt-1.5 flex flex-wrap gap-2">
            {options.map((option) => (
              <li key={option}>
                <button
                  type="button"
                  className="min-h-11 rounded-full border border-border-strong bg-white px-3 text-sm font-semibold hover:border-primary/35 hover:bg-primary-soft focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus disabled:opacity-50"
                  disabled={adding}
                  onClick={() => void add(option)}
                >
                  {option}
                </button>
              </li>
            ))}
          </ul>
        </div>
      ) : null}

      <InlineError>{error}</InlineError>
    </form>
  );
}
