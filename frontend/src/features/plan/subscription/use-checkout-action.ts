import { useMutation, useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { subscriptionApi } from "@/services/gomo-api";
import type { BillingCycle } from "@/types/api";

export type CheckoutAction =
  | { available: false }
  | {
      available: true;
      renews: boolean;
      renewing: boolean;
      start: () => void;
      loading: boolean;
      error: string | null;
    };

export function useCheckoutAction(billingCycle: BillingCycle): CheckoutAction {
  const { user } = useAuth();
  const status = useQuery({
    queryKey: ["subscription-status", user?.id],
    queryFn: subscriptionApi.status,
    enabled: Boolean(user),
  });
  const checkout = useMutation({
    mutationFn: () => subscriptionApi.checkout(billingCycle),
    onSuccess: ({ checkoutUrl }) => window.location.assign(checkoutUrl),
  });

  const renews = Boolean(status.data?.checkoutRenews);
  const paying = user?.premiumSource === "SUBSCRIPTION";
  const blocked = user?.premiumSource === "ADMIN" || (paying && (renews || Boolean(status.data?.renews)));

  if (!user || blocked || !status.data?.checkoutAvailable) return { available: false };

  return {
    available: true,
    renews,
    renewing: paying,
    start: () => checkout.mutate(),
    loading: checkout.isPending || checkout.isSuccess,
    error: checkout.error?.message ?? null,
  };
}
