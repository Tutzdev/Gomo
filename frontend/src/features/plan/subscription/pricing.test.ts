import { describe, expect, it } from "vitest";
import { BRAND } from "@/lib/brand";
import { planPrice, priceLabel } from "./pricing";

describe("cupom do Premium", () => {
  it("cobra o preço do plano escolhido", () => {
    expect(planPrice("ANNUAL")).toBe(BRAND.annualPrice);
    expect(planPrice("MONTHLY")).toBe(BRAND.monthlyPrice);
  });

  it("mostra o preço com o período do plano", () => {
    expect(priceLabel("ANNUAL")).toMatch(/\/ano$/);
    expect(priceLabel("MONTHLY")).toMatch(/\/mês$/);
  });
});
