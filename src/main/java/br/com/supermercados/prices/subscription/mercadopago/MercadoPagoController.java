package br.com.supermercados.prices.subscription.mercadopago;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.supermercados.prices.auth.AuthenticatedUser;
import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.subscription.StartCheckoutRequest;
import br.com.supermercados.prices.subscription.SubscriptionService;
import br.com.supermercados.prices.subscription.SubscriptionStatusResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
public class MercadoPagoController {

    private static final String PAYMENT = "payment";

    private final MercadoPagoPayments payments;
    private final MercadoPagoGateway gateway;
    private final SubscriptionService subscriptions;
    private final ObjectMapper json;

    public MercadoPagoController(
        MercadoPagoPayments payments,
        MercadoPagoGateway gateway,
        SubscriptionService subscriptions,
        ObjectMapper json) {

        this.payments = payments;
        this.gateway = gateway;
        this.subscriptions = subscriptions;
        this.json = json;
    }

    @PostMapping(MercadoPagoGateway.WEBHOOK_PATH)
    public ResponseEntity<Void> receive(
        @RequestParam(name = "type", required = false) String type,
        @RequestParam(name = "data.id", required = false) String dataId,
        @RequestParam(name = "topic", required = false) String topic,
        @RequestParam(name = "id", required = false) String legacyId,
        @RequestBody(required = false) byte[] body) {

        if (!gateway.available()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Pagamentos não configurados.");
        }

        String paymentId = paymentId(type, dataId, topic, legacyId, body);

        if (paymentId == null) {return ResponseEntity.ok().build();}

        try {
            payments.receive(paymentId);
        } catch (ApiException exception) {
            if (exception.getStatus() != HttpStatus.NOT_FOUND && exception.getStatus() != HttpStatus.BAD_REQUEST) {
                throw exception;
            }
        }

        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/v1/subscription/mercadopago/pix")
    public PixPaymentResponse openPix(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody StartCheckoutRequest request) {

        return payments.openPix(user.id(), request.billingCycle());
    }

    @PostMapping("/api/v1/subscription/mercadopago/pix/{paymentId}/confirm")
    public PixStatusResponse confirmPix(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable String paymentId) {

        return payments.confirmPix(user.id(), paymentId);
    }

    @PostMapping("/api/v1/subscription/mercadopago/confirm")
    public SubscriptionStatusResponse confirm(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody ConfirmPaymentRequest request) {

        payments.confirm(user.id(), request.paymentId());

        return subscriptions.status(user.id());
    }

    private String paymentId(
        String type,
        String dataId,
        String topic,
        String legacyId,
        byte[] body) {

        if (PAYMENT.equals(type) && dataId != null) {return dataId;}

        if (PAYMENT.equals(topic) && legacyId != null) {return legacyId;}

        if (body == null || body.length == 0) {return null;}

        try {
            JsonNode notification = json.readTree(body);
            String id = notification.path("data").path("id").asString("");

            return PAYMENT.equals(notification.path("type").asString("")) && !id.isBlank() ? id : null;
        } catch (JacksonException exception) {
            return null;
        }
    }

    public record ConfirmPaymentRequest(@NotBlank String paymentId) {}
}
