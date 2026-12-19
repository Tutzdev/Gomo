import { useState } from "react";
import { EMPTY_PRICE_RANGE, readPriceRange, type PriceRangeText } from "@/features/catalog/price-range";
import { useDebouncedValue } from "@/lib/use-debounced-value";

const TYPING_DELAY_MS = 500;

export function usePriceRange() {
  const [text, setText] = useState<PriceRangeText>(EMPTY_PRICE_RANGE);
  const settled = useDebouncedValue(text, TYPING_DELAY_MS);
  const { range, error } = readPriceRange(settled);

  return {
    text,
    setText,
    range,
    error,
    filled: Boolean(text.minimum.trim() || text.maximum.trim()),
    clear: () => setText(EMPTY_PRICE_RANGE),
  };
}
