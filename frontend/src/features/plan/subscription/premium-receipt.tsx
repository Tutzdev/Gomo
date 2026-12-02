import { Check } from "lucide-react";
import { BRAND, formatCurrency } from "@/lib/brand";
import type { BillingCycle } from "@/types/api";
import { PlanActions } from "./plan-picker";
import { planPrice, totalToday } from "./pricing";
import type { CheckoutAction } from "./use-checkout-action";
import type { TrialAction } from "./use-trial-action";

const ANNUAL_DISCOUNT = Math.round((1 - BRAND.annualPrice / (BRAND.monthlyPrice * 12)) * 100);

const items = [
  { premium: "Todos os mercados da cidade", free: "No grátis, só os 3 mais baratos" },
  { premium: "Onde comprar cada item da lista", free: "No grátis, só o total da economia" },
  { premium: "Listas e produtos sem limite", free: "No grátis, 1 lista com até 10 produtos" },
  { premium: "Rota até os mercados, na ordem da visita", free: "Não tem no grátis" },
  { premium: "Alerta de preço a cada coleta", free: "No grátis, 2 alertas e aviso 1 vez ao dia" },
  { premium: "Histórico de preço de 90 dias", free: "Não tem no grátis" },
];

export function PremiumReceipt({
  cycle,
  onCycleChange,
  action,
  checkout,
}: {
  cycle: BillingCycle;
  onCycleChange: (cycle: BillingCycle) => void;
  action: TrialAction;
  checkout: CheckoutAction;
}) {
  const annual = cycle === "ANNUAL";
  const trialFirst = action.kind === "sign-up" || action.kind === "start-trial";

  return (
    <div className="receipt-wrap">
      <section className="receipt" aria-labelledby="receipt-title">
        <h2 id="receipt-title" className="text-center font-display text-2xl font-bold">Gomo Premium</h2>
        <p className="mt-1 text-center text-sm text-muted">7 dias grátis, sem cartão</p>

        <CycleSwitch cycle={cycle} onChange={onCycleChange} />

        <ul className="receipt__items" aria-label="O que o Premium inclui">
          {items.map((item) => (
            <li key={item.premium} className="receipt__item">
              <Check className="mt-0.5 size-5 shrink-0 text-primary" strokeWidth={2.5} aria-hidden />
              <span>
                <span className="block font-semibold">{item.premium}</span>
                <span className="block text-xs text-muted">{item.free}</span>
              </span>
            </li>
          ))}
        </ul>

        {action.kind !== "has-premium" ? (
          <dl className="receipt__totals">
            <div className="receipt__line">
              <dt>Plano {annual ? "anual" : "mensal"}</dt>
              <dd>{formatCurrency(planPrice(cycle))}</dd>
            </div>
            <p className="receipt__note">
              {annual
                ? `${formatCurrency(BRAND.annualPrice / 12)} por mês, ${ANNUAL_DISCOUNT}% a menos que o mensal`
                : "Sem fidelidade, cancele quando quiser"}
            </p>
            {trialFirst ? (
              <div className="receipt__line">
                <dt>Primeiros 7 dias</dt>
                <dd>grátis</dd>
              </div>
            ) : null}
            <div className="receipt__line receipt__line--total">
              <dt>Total hoje</dt>
              <dd>{formatCurrency(totalToday(cycle, trialFirst))}</dd>
            </div>
          </dl>
        ) : null}

        <div className="mt-6">
          <PlanActions action={action} checkout={checkout} cycle={cycle} />
        </div>

        {checkout.available ? (
          <p className="mt-4 text-center text-xs leading-5 text-muted">
            Pagamento na página segura da AbacatePay. Cancele no seu perfil quando quiser, sem multa.
          </p>
        ) : null}
      </section>
    </div>
  );
}

function CycleSwitch({ cycle, onChange }: { cycle: BillingCycle; onChange: (cycle: BillingCycle) => void }) {
  return (
    <fieldset className="cycle-switch">
      <legend className="sr-only">Forma de pagamento</legend>
      <CycleOption value="ANNUAL" label="Anual" checked={cycle === "ANNUAL"} onChange={onChange} />
      <CycleOption value="MONTHLY" label="Mensal" checked={cycle === "MONTHLY"} onChange={onChange} />
    </fieldset>
  );
}

function CycleOption({
  value,
  label,
  checked,
  onChange,
}: {
  value: BillingCycle;
  label: string;
  checked: boolean;
  onChange: (cycle: BillingCycle) => void;
}) {
  return (
    <label className="cycle-switch__option">
      <input type="radio" name="billing-cycle" value={value} checked={checked} onChange={() => onChange(value)} />
      {label}
    </label>
  );
}
