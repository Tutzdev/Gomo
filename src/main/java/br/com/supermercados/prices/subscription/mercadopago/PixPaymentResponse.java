package br.com.supermercados.prices.subscription.mercadopago;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.supermercados.prices.subscription.BillingCycle;

public record PixPaymentResponse(
        String paymentId,
        BillingCycle billingCycle,
        BigDecimal amount,
        String copyPaste,
        String imageBase64,
        Instant expiresAt,
        String receiverName) {}
