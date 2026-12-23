package br.com.supermercados.prices.subscription.mercadopago;

import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.subscription.PaidSubscriptionService;
import br.com.supermercados.prices.subscription.PaymentEvent;

@Service
public class MercadoPagoPayments {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoPayments.class);

    private final MercadoPagoGateway gateway;
    private final MercadoPagoProperties properties;
    private final PaidSubscriptionService subscriptions;

    public MercadoPagoPayments(
        MercadoPagoGateway gateway,
        MercadoPagoProperties properties,
        PaidSubscriptionService subscriptions) {

        this.gateway = gateway;
        this.properties = properties;
        this.subscriptions = subscriptions;
    }

    public void receive(String paymentId) {
        event(gateway.payment(paymentId)).ifPresent(subscriptions::apply);
    }

    public void confirm(UUID userId, String paymentId) {
        MercadoPagoPayment payment = gateway.payment(paymentId);
        String checkoutId = payment.externalReference();

        if (checkoutId == null || !subscriptions.ownsCheckout(userId, checkoutId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Pagamento não encontrado.");
        }

        event(payment).ifPresent(subscriptions::apply);
    }

    private Optional<PaymentEvent> event(MercadoPagoPayment payment) {
        if (payment.liveMode() != properties.isLiveMode()) {
            log.warn("Pagamento {} de outro ambiente do Mercado Pago ignorado", payment.id());
            return Optional.empty();
        }

        String eventId = "mercadopago:" + payment.id() + ":" + payment.status();

        if (payment.approved()) {
            if (!"BRL".equals(payment.currency()) || !properties.isPlanPrice(payment.amount())) {
                log.error("Pagamento {} aprovado com valor fora dos planos: {} {}",
                        payment.id(), payment.amount(), payment.currency());
                return Optional.empty();
            }

            return Optional.of(PaymentEvent.oneTime(
                eventId,
                PaymentEvent.Type.PAYMENT_APPROVED,
                payment.externalReference(),
                payment.approvedAt()));
        }

        if (payment.reversed()) {
            return Optional.of(PaymentEvent.oneTime(
                eventId,
                PaymentEvent.Type.PAYMENT_REVERSED,
                payment.externalReference(),
                null));
        }

        return Optional.empty();
    }
}
