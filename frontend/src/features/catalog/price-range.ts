export interface PriceRange {
  minPrice?: number;
  maxPrice?: number;
}

export interface PriceRangeText {
  minimum: string;
  maximum: string;
}

export const EMPTY_PRICE_RANGE: PriceRangeText = { minimum: "", maximum: "" };

const MAXIMUM_PRICE = 100_000;
const THOUSANDS = /^\d{1,3}(\.\d{3})+$/;
const AMOUNT = /^\d+(\.\d{0,2})?$/;

export function parsePrice(text: string): number | null {
  const typed = text.replace(/R\$|\s/g, "");
  const decimal = typed.includes(",") || THOUSANDS.test(typed)
    ? typed.replaceAll(".", "").replace(",", ".")
    : typed;

  if (!AMOUNT.test(decimal)) {return null;}

  const price = Number(decimal);

  return price <= MAXIMUM_PRICE ? price : null;
}

export function readPriceRange({ minimum, maximum }: PriceRangeText): { range: PriceRange; error?: string } {
  const minPrice = minimum.trim() ? parsePrice(minimum) : undefined;
  const maxPrice = maximum.trim() ? parsePrice(maximum) : undefined;

  if (minPrice === null || maxPrice === null) {
    return { range: {}, error: "Digite um preço como 12,50." };
  }

  if (minPrice !== undefined && maxPrice !== undefined && minPrice > maxPrice) {
    return { range: {}, error: "O mínimo não pode ser maior que o máximo." };
  }

  return { range: { minPrice, maxPrice } };
}
