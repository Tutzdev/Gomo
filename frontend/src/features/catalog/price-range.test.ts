import { describe, expect, it } from "vitest";
import { parsePrice, readPriceRange } from "@/features/catalog/price-range";

describe("parsePrice", () => {
  it.each([
    ["12,50", 12.5],
    ["12.50", 12.5],
    ["12", 12],
    ["12,", 12],
    ["R$ 7,9", 7.9],
    ["1.234,56", 1234.56],
    ["1.200", 1200],
    ["0", 0],
  ])("lê %s", (text, price) => {
    expect(parsePrice(text)).toBe(price);
  });

  it.each(["abc", "-5", "12,345", "1,2,3", "100001", ","])("recusa %s", (text) => {
    expect(parsePrice(text)).toBeNull();
  });
});

describe("readPriceRange", () => {
  it("aceita só um dos lados", () => {
    expect(readPriceRange({ minimum: "", maximum: "20" })).toEqual({ range: { minPrice: undefined, maxPrice: 20 } });
    expect(readPriceRange({ minimum: "5", maximum: " " })).toEqual({ range: { minPrice: 5, maxPrice: undefined } });
  });

  it("não filtra enquanto a faixa está errada", () => {
    expect(readPriceRange({ minimum: "20", maximum: "10" })).toEqual({
      range: {},
      error: "O mínimo não pode ser maior que o máximo.",
    });
    expect(readPriceRange({ minimum: "x", maximum: "10" }).range).toEqual({});
  });
});
