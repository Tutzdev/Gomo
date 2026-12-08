import { useQuery } from "@tanstack/react-query";
import { NativeButton } from "@/components/ui/native-button";
import { useAuth } from "@/features/auth/auth-context";
import { subscriptionApi } from "@/services/gomo-api";
import { daysUntil, expiryMessage } from "./premium-expiry";

const NOTICE_DAYS = 5;

export function PremiumExpiryNotice() {
  const { user } = useAuth();
  const paid = user?.premiumSource === "SUBSCRIPTION" && Boolean(user.paidUntil);
  const status = useQuery({
    queryKey: ["subscription-status", user?.id],
    queryFn: subscriptionApi.status,
    enabled: paid,
  });

  if (!paid || !user?.paidUntil || !status.data) return null;
  if (status.data.renews || status.data.checkoutRenews || !status.data.checkoutAvailable) return null;

  const daysLeft = daysUntil(user.paidUntil, Date.now());

  if (daysLeft > NOTICE_DAYS) return null;

  return (
    <div role="status" className="mb-4 flex flex-col gap-3 rounded-xl border border-warning/30 bg-warning-soft p-4 sm:flex-row sm:items-center sm:justify-between">
      <p className="text-foreground">
        <span className="font-semibold">{expiryMessage(daysLeft)}</span>{" "}
        Renove por Pix ou cartão para continuar vendo todos os mercados.
      </p>
      <NativeButton to="/assinar?origem=aviso" size="sm">
        Renovar
      </NativeButton>
    </div>
  );
}
