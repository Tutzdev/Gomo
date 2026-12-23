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
        boolean liveMode,
        PixCode pix) {

    static final String APPROVED = "approved";

    boolean approved() {
        return APPROVED.equals(status);
    }

    boolean waiting() {
        return "pending".equals(status) || "in_process".equals(status) || "authorized".equals(status);
    }

    boolean reversed() {
        return "refunded".equals(status) || "charged_back".equals(status);
    }

    record PixCode(String copyPaste, String imageBase64, Instant expiresAt) {}
}
