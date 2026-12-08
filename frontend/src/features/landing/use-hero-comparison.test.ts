import { describe, expect, it } from "vitest";
import { heroRows } from "./use-hero-comparison";

const offer = (store: string, price: number) => ({ store, price });

describe("heroRows", () => {
  it("shows the cheapest, a middle and the most expensive market", () => {
    const rows = heroRows([
      offer("C", 12),
      offer("A", 10),
      offer("E", 14),
      offer("B", 11),
      offer("D", 13),
    ]);

    expect(rows.map((row) => row.store)).toEqual(["A", "C", "E"]);
  });

  it("keeps every market when there are three or fewer, cheapest first", () => {
    const rows = heroRows([offer("B", 7.45), offer("A", 4.49)]);

    expect(rows.map((row) => row.store)).toEqual(["A", "B"]);
  });
});
