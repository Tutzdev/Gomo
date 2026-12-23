package br.com.supermercados.prices.subscription.mercadopago;

import java.math.BigDecimal;
import java.time.Instant;

record MercadoPagoPayment(
        String id,
        String status,
        String externalReference,
        Instant approvedAt,
        BigDecimal amount,
        String currency,
        boolean liveMode) {

    static final String APPROVED = "approved";

    boolean approved() {
        return APPROVED.equals(status);
    }

    boolean reversed() {
        return "refunded".equals(status) || "charged_back".equals(status);
    }
}
