import { InlineError } from "@/components/ui/feedback";
import { NativeButton } from "@/components/ui/native-button";
import type { BillingCycle } from "@/types/api";
import type { CheckoutAction } from "./use-checkout-action";
import type { TrialAction } from "./use-trial-action";

const formatDate = (value: string) =>
  new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "long" }).format(new Date(value));

export function PlanActions({
  action,
  checkout,
  cycle,
  compact = false,
}: {
  action: TrialAction;
  checkout: CheckoutAction;
  cycle: BillingCycle;
  compact?: boolean;
}) {
  if (!checkout.available) return <TrialButton action={action} compact={compact} />;
  const pay = (
    <NativeButton size="lg" glow className="pill-button w-full" loading={checkout.loading} onClick={checkout.start}>
      {compact ? "Assinar" : `Assinar o plano ${cycle === "ANNUAL" ? "anual" : "mensal"}`}
    </NativeButton>
  );
  if (compact || action.kind === "trial-used") {
    return (
      <div className="grid gap-2">
        {pay}
        {checkout.error ? <InlineError>{checkout.error}</InlineError> : null}
      </div>
    );
  }
  return (
    <div className="grid gap-3">
      {pay}
      {checkout.error ? <InlineError>{checkout.error}</InlineError> : null}
      {action.kind === "start-trial" ? (
        <>
          <NativeButton size="lg" variant="secondary" className="pill-button w-full" loading={action.loading} onClick={action.start}>
            Testar 7 dias grátis antes
          </NativeButton>
          {action.error ? <InlineError>{action.error}</InlineError> : null}
        </>
      ) : (
        <TrialButton action={action} />
      )}
    </div>
  );
}

function TrialButton({ action, compact = false }: { action: TrialAction; compact?: boolean }) {
  const trialLabel = compact ? "Testar grátis" : "Começar 7 dias grátis";

  switch (action.kind) {
    case "sign-up":
      return (
        <div className="grid gap-2">
          <NativeButton to={action.to} size="lg" glow className="pill-button w-full">{trialLabel}</NativeButton>
          {!compact ? <p className="text-center text-xs text-muted">Crie sua conta grátis e ative o teste em seguida.</p> : null}
        </div>
      );
    case "start-trial":
      return (
        <div className="grid gap-2">
          <NativeButton size="lg" glow className="pill-button w-full" loading={action.loading} onClick={action.start}>
            {trialLabel}
          </NativeButton>
          {action.error ? <InlineError>{action.error}</InlineError> : null}
        </div>
      );
    case "has-premium":
      return (
        <div className="grid gap-2">
          <p role="status" className="rounded-lg bg-success-soft px-3 py-2.5 text-center text-sm font-semibold text-success">
            {action.trialEndsAt ? `Premium ativo até ${formatDate(action.trialEndsAt)}` : "Sua conta já tem o Premium"}
          </p>
          <NativeButton to="/app/produtos" size="lg" className="pill-button w-full">Buscar preços</NativeButton>
        </div>
      );
    case "trial-used":
      return (
        <p className="rounded-lg bg-surface-strong px-3 py-2.5 text-center text-sm">
          Seu teste grátis já foi usado. A assinatura paga abre em breve; até lá o plano grátis continua disponível.
        </p>
      );
  }
}
