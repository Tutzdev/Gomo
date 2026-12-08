import { InlineError } from "@/components/ui/feedback";
import { NativeButton } from "@/components/ui/native-button";
import type { BillingCycle } from "@/types/api";
import type { CheckoutAction } from "./use-checkout-action";
import type { PlanAction } from "./use-plan-action";

export function PlanActions({
  action,
  checkout,
  cycle,
  compact = false,
}: {
  action: PlanAction;
  checkout: CheckoutAction;
  cycle: BillingCycle;
  compact?: boolean;
}) {
  if (checkout.available) {
    const period = cycle === "ANNUAL" ? "1 ano" : "1 mês";
    const label = checkout.renewing
      ? compact ? "Renovar" : `Renovar por ${period}`
      : compact ? "Assinar" : `Assinar o plano ${cycle === "ANNUAL" ? "anual" : "mensal"}`;

    return (
      <div className="grid gap-2">
        <NativeButton size="lg" glow className="pill-button w-full" loading={checkout.loading} onClick={checkout.start}>
          {label}
        </NativeButton>
        {checkout.error ? <InlineError>{checkout.error}</InlineError> : null}
      </div>
    );
  }

  switch (action.kind) {
    case "sign-up":
      return (
        <div className="grid gap-2">
          <NativeButton to={action.to} size="lg" glow className="pill-button w-full">
            {compact ? "Criar conta" : "Criar conta para assinar"}
          </NativeButton>
          {!compact ? <p className="text-center text-xs text-muted">Crie sua conta grátis e assine em seguida.</p> : null}
        </div>
      );
    case "has-premium":
      return (
        <div className="grid gap-2">
          <p role="status" className="rounded-lg bg-success-soft px-3 py-2.5 text-center text-sm font-semibold text-success">
            Sua conta já tem o Premium
          </p>
          <NativeButton to="/app/produtos" size="lg" className="pill-button w-full">Buscar preços</NativeButton>
        </div>
      );
    case "free":
      return compact ? (
        <p className="text-sm font-semibold text-muted">Em breve</p>
      ) : (
        <p className="rounded-lg bg-surface-strong px-3 py-2.5 text-center text-sm">
          A assinatura do Premium abre em breve. Até lá, o plano grátis continua disponível.
        </p>
      );
  }
}
