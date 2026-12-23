import { useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, Plus } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { BrandLogo } from "@/components/brand-logo";
import { useAuth } from "@/features/auth/auth-context";
import { PixPayment } from "@/features/plan/subscription/pix-payment";
import { PlanActions } from "@/features/plan/subscription/plan-picker";
import { PremiumReceipt } from "@/features/plan/subscription/premium-receipt";
import { priceLabel } from "@/features/plan/subscription/pricing";
import { useCheckoutAction } from "@/features/plan/subscription/use-checkout-action";
import { usePlanAction } from "@/features/plan/subscription/use-plan-action";
import { formatCurrency } from "@/lib/brand";
import { useDefaultCityId } from "@/lib/use-default-city";
import { subscriptionApi } from "@/services/gomo-api";
import type { BillingCycle, PremiumValue } from "@/types/api";

const questions = [
  {
    question: "Tem fidelidade ou cobrança automática?",
    answer:
      "Não. Você paga 1 mês ou 1 ano por Pix ou cartão, e nada é cobrado de novo sem você pedir. Perto do vencimento o Gomo avisa; se você não renovar, a conta volta ao plano grátis com as suas listas guardadas.",
  },
  {
    question: "Os preços são atualizados mesmo?",
    answer:
      "Sim. O Gomo lê os preços que os próprios mercados publicam na loja online, até três vezes por dia, às 6h, 12h e 18h. Cada preço mostra quando foi lido, e mercado sem preço recente fica fora da comparação em vez de aparecer com valor velho.",
  },
  {
    question: "Funciona na minha cidade?",
    answer:
      "O Gomo compara as cidades onde já tem preços, e novas cidades entram aos poucos. No plano grátis você já vê quais mercados da sua cidade aparecem. Se a sua cidade ainda não está lá, o Premium não muda isso, então confira no grátis primeiro.",
  },
];

export function SubscriptionPage() {
  const { user } = useAuth();
  const [cycle, setCycle] = useState<BillingCycle>("MONTHLY");
  const action = usePlanAction();
  const checkout = useCheckoutAction(cycle);
  const payingWithPix = checkout.available && checkout.pix !== null;
  const [searchParams] = useSearchParams();
  const returnedFromPayment = searchParams.get("pagamento") === "concluido";
  const cityId = useDefaultCityId({ signedIn: Boolean(user) });
  const premiumValue = useQuery({
    queryKey: ["premium-value", cityId],
    queryFn: () => subscriptionApi.premiumValue(cityId),
    enabled: Boolean(user && !user.premium && cityId),
  });
  const value = premiumValue.data?.savings ? premiumValue.data : null;

  return (
    <div className="subscription-page min-h-screen text-foreground">
      <header className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-5 sm:px-6">
        <Link to="/" aria-label="Gomo, página inicial" className="rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus">
          <BrandLogo />
        </Link>
        <Link to={user ? "/app" : "/"} className="inline-flex min-h-11 items-center gap-2 rounded-md px-2 font-semibold text-muted hover:text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus">
          <ArrowLeft className="size-4" aria-hidden />
          {user ? "Voltar ao app" : "Voltar"}
        </Link>
      </header>

      <main className="subscription-main">
        <section className="subscription-intro" aria-labelledby="subscription-title">
          {returnedFromPayment && user ? <PaymentReturnNotice /> : null}
          <h1 id="subscription-title" className="font-display text-[clamp(2.25rem,5vw,3.5rem)] font-bold leading-[1.05] tracking-[-0.03em] text-balance">
            {value ? `Economize ${formatCurrency(value.savings!)} na sua próxima compra` : "Pague menos no mercado sem pesquisar loja por loja"}
          </h1>
          <p className="mt-5 max-w-xl text-lg leading-8 text-muted">
            O Gomo junta os preços dos mercados da sua cidade. O Premium mostra todos eles e diz onde comprar cada item da sua lista.
          </p>
          {value ? <ValueProof value={value} /> : null}
        </section>

        <div className="subscription-receipt">
          {checkout.available && checkout.pix ? (
            <PixPayment
              pix={checkout.pix}
              onPayWithCard={checkout.payWithCard}
              onBack={checkout.closePix}
              cardLoading={checkout.cardLoading}
              error={checkout.error}
            />
          ) : (
            <PremiumReceipt cycle={cycle} onCycleChange={setCycle} action={action} checkout={checkout} />
          )}
        </div>

        <section className="subscription-questions" aria-labelledby="questions-title">
          <h2 id="questions-title" className="font-display text-2xl font-bold">Dúvidas comuns</h2>
          <div className="mt-4 border-t border-border-strong">
            {questions.map(({ question, answer }) => (
              <details key={question} className="group border-b border-border-strong">
                <summary className="flex min-h-14 cursor-pointer list-none items-center justify-between gap-4 py-3 font-bold focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus">
                  {question}
                  <Plus className="size-5 shrink-0 text-primary transition-transform duration-200 group-open:rotate-45 motion-reduce:transition-none" aria-hidden />
                </summary>
                <p className="max-w-xl pb-5 pr-8 leading-7 text-muted">{answer}</p>
              </details>
            ))}
          </div>
        </section>
      </main>

      {payingWithPix ? null : (
        <div className="subscription-sticky-cta" role="region" aria-label="Assinar o Premium">
          <div className="min-w-0">
            <p className="truncate font-bold">Premium {cycle === "ANNUAL" ? "anual" : "mensal"}</p>
            <p className="truncate text-xs text-muted">{priceLabel(cycle)}</p>
          </div>
          <div className="shrink-0">
            <PlanActions action={action} checkout={checkout} cycle={cycle} compact />
          </div>
        </div>
      )}
    </div>
  );
}

const CONFIRMATION_CHECKS = 10;
const CONFIRMATION_INTERVAL_MS = 3000;

const PENDING_PAYMENT = ["pending", "in_process"];

function PaymentReturnNotice() {
  const { user, refreshUser } = useAuth();
  const queryClient = useQueryClient();
  const [searchParams] = useSearchParams();
  const [checks, setChecks] = useState(0);
  const paymentId = searchParams.get("payment_id") ?? searchParams.get("collection_id");
  const pending = PENDING_PAYMENT.includes(searchParams.get("status") ?? searchParams.get("collection_status") ?? "");
  const confirmed = user?.premiumSource === "SUBSCRIPTION";

  useEffect(() => {
    if (!paymentId || paymentId === "null") return;

    void subscriptionApi.confirmMercadoPago(paymentId).then(() => refreshUser()).catch(() => undefined);
  }, [paymentId, refreshUser]);

  useEffect(() => {
    if (confirmed) {
      void queryClient.invalidateQueries();
      return;
    }
    if (checks >= CONFIRMATION_CHECKS) return;
    const timer = window.setTimeout(() => {
      void refreshUser().finally(() => setChecks((value) => value + 1));
    }, CONFIRMATION_INTERVAL_MS);
    return () => window.clearTimeout(timer);
  }, [checks, confirmed, queryClient, refreshUser]);

  return (
    <p role="status" className="mb-6 rounded-lg bg-success-soft px-4 py-3 font-semibold text-success">
      {confirmed
        ? "Pagamento confirmado. Seu Premium está ativo."
        : pending
          ? "Pagamento em andamento. Assim que o Pix ou o cartão for aprovado, seu Premium é ativado sozinho."
          : checks < CONFIRMATION_CHECKS
          ? "Pagamento recebido. Ativando o seu Premium, leva alguns segundos…"
          : "A confirmação do pagamento ainda não chegou. Ela pode levar alguns minutos; atualize a página daqui a pouco."}
    </p>
  );
}

function ValueProof({ value }: { value: PremiumValue }) {
  return (
    <p className="mt-6 max-w-xl border-l-4 border-primary pl-4 leading-7">
      Calculado com a sua lista “{value.listName}”: comprar cada item onde ele custa menos, entre {value.storeCount} mercados, sai{" "}
      {formatCurrency(value.savings!)} mais barato do que fazer tudo no melhor mercado sozinho.
    </p>
  );
}
