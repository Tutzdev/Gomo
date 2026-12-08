package br.com.supermercados.prices.subscription;

import java.time.Instant;

public record PaymentEvent(
        String id,
        Type type,
        String subscriptionId,
        String checkoutId,
        BillingCycle cycle,
        Instant paidAt,
        boolean paymentsExhausted) {

    public static PaymentEvent oneTime(
        String id,
        Type type,
        String checkoutId,
        Instant paidAt) {

        return new PaymentEvent(
            id,
            type,
            null,
            checkoutId,
            null,
            paidAt,
            false);
    }

    public enum Type {
        SUBSCRIPTION_STARTED,
        SUBSCRIPTION_RENEWED,
        SUBSCRIPTION_CANCELLED,
        PAYMENT_FAILED,
        PAYMENT_APPROVED,
        PAYMENT_REVERSED,
        OTHER
    }
}
