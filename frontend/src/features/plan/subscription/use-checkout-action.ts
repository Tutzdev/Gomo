import { useMutation, useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { subscriptionApi } from "@/services/gomo-api";
import type { BillingCycle } from "@/types/api";

export type CheckoutAction =
  | { available: false }
  | { available: true; start: () => void; loading: boolean; error: string | null };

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

  const paying = user?.premiumSource === "SUBSCRIPTION" || user?.premiumSource === "ADMIN";
  if (!user || paying || !status.data?.checkoutAvailable) return { available: false };
  return {
    available: true,
    start: () => checkout.mutate(),
    loading: checkout.isPending || checkout.isSuccess,
    error: checkout.error?.message ?? null,
  };
}
