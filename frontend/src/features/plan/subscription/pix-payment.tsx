import { useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useRef, useState } from "react";
import { InlineError } from "@/components/ui/feedback";
import { NativeButton } from "@/components/ui/native-button";
import { useAuth } from "@/features/auth/auth-context";
import { formatCurrency } from "@/lib/brand";
import { subscriptionApi } from "@/services/gomo-api";
import type { PixPayment as Pix } from "@/types/api";

const CHECK_INTERVAL_MS = 5000;
const COPIED_LABEL_MS = 2500;

export function PixPayment({
  pix,
  onPayWithCard,
  onBack,
  cardLoading,
  error,
}: {
  pix: Pix;
  onPayWithCard: () => void;
  onBack: () => void;
  cardLoading: boolean;
  error: string | null;
}) {
  const panel = useRef<HTMLDivElement>(null);
  const status = usePixStatus(pix.paymentId);

  useEffect(() => {
    panel.current?.scrollIntoView({ block: "start" });
  }, []);

  return (
    <div ref={panel} className="receipt-wrap scroll-mt-4">
      <section className="receipt grid justify-items-center text-center" aria-labelledby="pix-title">
        {status === "APPROVED" ? (
          <PixApproved />
        ) : status === "ENDED" ? (
          <PixEnded onBack={onBack} />
        ) : (
          <PixWaiting pix={pix} onPayWithCard={onPayWithCard} onBack={onBack} cardLoading={cardLoading} error={error} />
        )}
      </section>
    </div>
  );
}

function usePixStatus(paymentId: string) {
  const { refreshUser } = useAuth();
  const queryClient = useQueryClient();
  const { data } = useQuery({
    queryKey: ["pix-status", paymentId],
    queryFn: () => subscriptionApi.confirmPix(paymentId),
    refetchInterval: ({ state }) => (state.data && state.data.status !== "WAITING" ? false : CHECK_INTERVAL_MS),
    refetchOnWindowFocus: ({ state }) => (state.data?.status === "WAITING" ? "always" : false),
    retry: false,
  });
  const status = data?.status ?? "WAITING";

  useEffect(() => {
    if (status !== "APPROVED") return;

    void refreshUser().then(() =>
      queryClient.invalidateQueries({ predicate: ({ queryKey }) => queryKey[0] !== "pix-status" }),
    );
  }, [queryClient, refreshUser, status]);

  return status;
}

function PixWaiting({
  pix,
  onPayWithCard,
  onBack,
  cardLoading,
  error,
}: {
  pix: Pix;
  onPayWithCard: () => void;
  onBack: () => void;
  cardLoading: boolean;
  error: string | null;
}) {
  const codeInput = useRef<HTMLInputElement>(null);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    if (!copied) return;

    const timer = window.setTimeout(() => setCopied(false), COPIED_LABEL_MS);

    return () => window.clearTimeout(timer);
  }, [copied]);

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(pix.copyPaste);
      setCopied(true);
    } catch {
      codeInput.current?.select();
    }
  };

  return (
    <>
      <p className="font-semibold text-primary">Gomo Premium por {pix.billingCycle === "ANNUAL" ? "1 ano" : "1 mês"}</p>
      <h2 id="pix-title" className="mt-1 font-display text-2xl font-bold">Pague {formatCurrency(pix.amount)} com Pix</h2>

      <img
        src={`data:image/png;base64,${pix.imageBase64}`}
        width={220}
        height={220}
        alt="QR code do Pix"
        className="mt-4 [image-rendering:pixelated]"
      />
      <p className="mt-2 text-sm text-muted">Aponte a câmera do app do seu banco ou copie o código.</p>

      <input
        ref={codeInput}
        value={pix.copyPaste}
        readOnly
        aria-label="Código Pix copia e cola"
        onFocus={(event) => event.target.select()}
        className="mt-4 min-h-11 w-full text-ellipsis rounded-lg border border-border-strong bg-white px-3 text-sm text-muted focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus"
      />
      <NativeButton size="lg" className="pill-button mt-3 w-full" onClick={() => void copyCode()}>
        {copied ? "Código copiado" : "Copiar código Pix"}
      </NativeButton>

      <p role="status" className="mt-5 flex items-center gap-2 font-semibold">
        <span className="size-2.5 animate-pulse rounded-full bg-primary motion-reduce:animate-none" aria-hidden />
        Aguardando seu pagamento
      </p>
      <p className="mt-1 text-sm text-muted">
        O Premium é liberado sozinho.{pix.expiresAt ? ` Código válido até ${formatHour(pix.expiresAt)}.` : ""}
      </p>

      {pix.receiverName ? (
        <p className="mt-4 w-full rounded-lg bg-surface-strong px-3 py-2.5 text-sm">
          No app do banco aparece <strong>{pix.receiverName}</strong>, responsável pelo Gomo.
        </p>
      ) : null}

      <NativeButton
        variant="secondary"
        size="lg"
        className="pill-button mt-5 w-full"
        loading={cardLoading}
        onClick={onPayWithCard}
      >
        Prefiro pagar com cartão
      </NativeButton>
      {error ? <InlineError>{error}</InlineError> : null}
      <BackButton onBack={onBack} />
    </>
  );
}

function PixApproved() {
  return (
    <>
      <h2 id="pix-title" className="font-display text-2xl font-bold">Pagamento confirmado</h2>
      <p role="status" className="mt-2 text-muted">Seu Gomo Premium já está ativo.</p>
      <NativeButton to="/app/produtos" size="lg" className="pill-button mt-6 w-full">Buscar preços</NativeButton>
    </>
  );
}

function PixEnded({ onBack }: { onBack: () => void }) {
  return (
    <>
      <h2 id="pix-title" className="font-display text-2xl font-bold">Este código não vale mais</h2>
      <p role="status" className="mt-2 text-muted">Nada foi cobrado. Escolha o plano para gerar outro Pix.</p>
      <NativeButton size="lg" className="pill-button mt-6 w-full" onClick={onBack}>Escolher o plano</NativeButton>
    </>
  );
}

function BackButton({ onBack }: { onBack: () => void }) {
  return (
    <button
      type="button"
      onClick={onBack}
      className="mt-2 min-h-11 rounded-md px-2 font-semibold text-primary underline underline-offset-4 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus"
    >
      Voltar para o Gomo
    </button>
  );
}

function formatHour(value: string) {
  return new Intl.DateTimeFormat("pt-BR", { hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}
