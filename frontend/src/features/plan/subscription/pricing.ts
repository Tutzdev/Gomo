import { BRAND, formatCurrency } from "@/lib/brand";
import type { BillingCycle } from "@/types/api";

export function planPrice(cycle: BillingCycle) {
  return cycle === "ANNUAL" ? BRAND.annualPrice : BRAND.monthlyPrice;
}

export function priceLabel(cycle: BillingCycle) {
  return cycle === "ANNUAL" ? `${formatCurrency(BRAND.annualPrice)}/ano` : `${formatCurrency(BRAND.monthlyPrice)}/mês`;
}
