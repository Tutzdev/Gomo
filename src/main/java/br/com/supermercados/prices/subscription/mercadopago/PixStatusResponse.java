package br.com.supermercados.prices.subscription.mercadopago;

public record PixStatusResponse(PixStatus status) {

    public enum PixStatus { WAITING, APPROVED, ENDED }

    static PixStatusResponse from(MercadoPagoPayment payment) {
        if (payment.approved()) {return new PixStatusResponse(PixStatus.APPROVED);}

        return new PixStatusResponse(payment.waiting() ? PixStatus.WAITING : PixStatus.ENDED);
    }
}
