import { useMutation, useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { subscriptionApi } from "@/services/gomo-api";
import type { BillingCycle, PixPayment } from "@/types/api";

export type CheckoutAction =
  | { available: false }
  | {
      available: true;
      renews: boolean;
      renewing: boolean;
      start: () => void;
      pix: PixPayment | null;
      payWithCard: () => void;
      closePix: () => void;
      loading: boolean;
      cardLoading: boolean;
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

  const pix = useMutation({ mutationFn: () => subscriptionApi.openPix(billingCycle) });

  const renews = Boolean(status.data?.checkoutRenews);
  const paying = user?.premiumSource === "SUBSCRIPTION";
  const blocked = user?.premiumSource === "ADMIN" || (paying && (renews || Boolean(status.data?.renews)));

  const cardLoading = checkout.isPending || checkout.isSuccess;

  if (!user || blocked || !status.data?.checkoutAvailable) return { available: false };

  return {
    available: true,
    renews,
    renewing: paying,
    start: () => (renews ? checkout.mutate() : pix.mutate()),
    pix: pix.data ?? null,
    payWithCard: () => checkout.mutate(),
    closePix: pix.reset,
    loading: pix.isPending || (renews && cardLoading),
    cardLoading,
    error: (checkout.error ?? pix.error)?.message ?? null,
  };
}
