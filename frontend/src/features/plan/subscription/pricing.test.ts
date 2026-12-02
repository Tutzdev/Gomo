import { describe, expect, it } from "vitest";
import { BRAND } from "@/lib/brand";
import { planPrice, totalToday } from "./pricing";

describe("cupom do Premium", () => {
  it("cobra o preço do plano escolhido", () => {
    expect(planPrice("ANNUAL")).toBe(BRAND.annualPrice);
    expect(planPrice("MONTHLY")).toBe(BRAND.monthlyPrice);
  });

  it("não cobra nada hoje quando o teste grátis vem primeiro", () => {
    expect(totalToday("ANNUAL", true)).toBe(0);
    expect(totalToday("MONTHLY", true)).toBe(0);
  });

  it("cobra o plano hoje quando o teste grátis já foi usado", () => {
    expect(totalToday("ANNUAL", false)).toBe(BRAND.annualPrice);
    expect(totalToday("MONTHLY", false)).toBe(BRAND.monthlyPrice);
  });
});
