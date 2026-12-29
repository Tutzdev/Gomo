import { useMutation, useQuery } from "@tanstack/react-query";
import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/features/auth/auth-context";
import { subscriptionApi } from "@/services/gomo-api";
import type { BillingCycle, StartedCheckout } from "@/types/api";

const PAID_PATH = "/assinar?pagamento=concluido";

const PAYMENT_CHECK_INTERVAL_MS = 3000;

export type CheckoutAction =
  | { available: false }
  | {
      available: true;
      renews: boolean;
      renewing: boolean;
      start: () => void;
      loading: boolean;
      error: string | null;
      waiting: boolean;
      reopen: () => void;
      cancel: () => void;
    };

export function useCheckoutAction(billingCycle: BillingCycle): CheckoutAction {
  const { user, refreshUser } = useAuth();
  const navigate = useNavigate();
  const paymentTab = useRef<Window | null>(null);
  const [openCheckout, setOpenCheckout] = useState<StartedCheckout | null>(null);

  const status = useQuery({
    queryKey: ["subscription-status", user?.id],
    queryFn: subscriptionApi.status,
    enabled: Boolean(user),
  });
  const checkout = useMutation({
    mutationFn: () => subscriptionApi.checkout(billingCycle),
    onSuccess: (started) => {
      if (!paymentTab.current) {
        window.location.assign(started.checkoutUrl);
        return;
      }

      paymentTab.current.location.replace(started.checkoutUrl);
      setOpenCheckout(started);
    },
    onError: () => paymentTab.current?.close(),
  });
  const payment = useQuery({
    queryKey: ["checkout-status", openCheckout?.checkoutId],
    queryFn: () => subscriptionApi.checkoutStatus(openCheckout!.checkoutId),
    enabled: openCheckout !== null,
    refetchInterval: PAYMENT_CHECK_INTERVAL_MS,
    refetchIntervalInBackground: true,
    refetchOnWindowFocus: "always",
  });
  const paid = openCheckout !== null && payment.data?.paid === true;

  const resetCheckout = checkout.reset;

  useEffect(() => {
    if (!paid) {return;}

    paymentTab.current?.close();
    resetCheckout();
    setOpenCheckout(null);
    navigate(PAID_PATH);
    window.scrollTo(0, 0);
    void refreshUser();
  }, [navigate, paid, refreshUser, resetCheckout]);

  const renews = Boolean(status.data?.checkoutRenews);
  const paying = user?.premiumSource === "SUBSCRIPTION";
  const blocked = user?.premiumSource === "ADMIN" || (paying && (renews || Boolean(status.data?.renews)));

  if (!user || blocked || !status.data?.checkoutAvailable) return { available: false };

  return {
    available: true,
    renews,
    renewing: paying,
    start: () => {
      paymentTab.current = window.open("", "_blank");
      checkout.mutate();
    },
    loading: checkout.isPending || checkout.isSuccess,
    error: checkout.error?.message ?? null,
    waiting: openCheckout !== null,
    reopen: () => {
      if (paymentTab.current && !paymentTab.current.closed) {
        paymentTab.current.focus();
        return;
      }

      paymentTab.current = window.open(openCheckout!.checkoutUrl, "_blank");
    },
    cancel: () => {
      resetCheckout();
      setOpenCheckout(null);
    },
  };
}
