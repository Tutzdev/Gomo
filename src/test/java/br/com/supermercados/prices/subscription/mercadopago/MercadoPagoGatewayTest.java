package br.com.supermercados.prices.subscription.mercadopago;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.sun.net.httpserver.HttpServer;

import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.subscription.BillingCycle;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class MercadoPagoGatewayTest {

    private final JsonMapper json = JsonMapper.builder().build();
    private final List<Recorded> requests = new ArrayList<>();
    private HttpServer server;
    private int status;
    private String response;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            byte[] sent = exchange.getRequestBody().readAllBytes();

            requests.add(new Recorded(
                exchange.getRequestMethod(),
                exchange.getRequestURI().getPath(),
                exchange.getRequestHeaders().getFirst("Authorization"),
                exchange.getRequestHeaders().getFirst("X-Idempotency-Key"),
                sent.length == 0 ? null : json.readTree(sent)));

            byte[] body = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void opensACheckoutForTheAnnualPlanWithPixOrCardAndNoRenewal() {
        respond(201, """
                {"id":"123-abc","init_point":"https://www.mercadopago.com.br/checkout/v1/redirect?pref_id=123-abc",
                 "sandbox_init_point":"https://sandbox.mercadopago.com.br/checkout/v1/redirect?pref_id=123-abc"}
                """);

        var checkout = gateway(true).openSubscriptionCheckout(BillingCycle.ANNUAL);

        assertThat(checkout.url())
                .isEqualTo(URI.create("https://www.mercadopago.com.br/checkout/v1/redirect?pref_id=123-abc"));

        Recorded request = requests.getFirst();
        JsonNode item = request.body().path("items").get(0);

        assertThat(request.method()).isEqualTo("POST");
        assertThat(request.path()).isEqualTo("/checkout/preferences");
        assertThat(request.authorization()).isEqualTo("Bearer APP_USR-token");
        assertThat(request.idempotencyKey()).isEqualTo(checkout.id());
        assertThat(request.body().path("external_reference").asString()).isEqualTo(checkout.id());
        assertThat(item.path("unit_price").decimalValue()).isEqualByComparingTo("119.88");
        assertThat(item.path("currency_id").asString()).isEqualTo("BRL");
        assertThat(item.path("quantity").asInt()).isEqualTo(1);
        assertThat(request.body().path("back_urls").path("success").asString())
                .isEqualTo("https://gomo.example/assinar?pagamento=concluido");
        assertThat(request.body().path("back_urls").path("failure").asString())
                .isEqualTo("https://gomo.example/assinar");
        assertThat(request.body().path("auto_return").asString()).isEqualTo("approved");
        assertThat(request.body().path("notification_url").asString())
                .isEqualTo("https://gomo.example/api/v1/billing/mercadopago/webhook?source_news=webhooks");
        assertThat(request.body().path("payment_methods").path("excluded_payment_types").get(0).path("id")
                .asString()).isEqualTo("ticket");
    }

    @Test
    void theMonthlyPlanCostsFourteenNinety() {
        respond(201, """
                {"id":"1","init_point":"https://www.mercadopago.com.br/checkout/v1/redirect?pref_id=1"}
                """);

        gateway(true).openSubscriptionCheckout(BillingCycle.MONTHLY);

        JsonNode item = requests.getFirst().body().path("items").get(0);

        assertThat(item.path("unit_price").decimalValue()).isEqualByComparingTo("14.90");
    }

    @Test
    void testCredentialsUseTheSandboxPage() {
        respond(201, """
                {"id":"1","init_point":"https://www.mercadopago.com.br/checkout/v1/redirect?pref_id=1",
                 "sandbox_init_point":"https://sandbox.mercadopago.com.br/checkout/v1/redirect?pref_id=1"}
                """);

        var checkout = gateway(false).openSubscriptionCheckout(BillingCycle.MONTHLY);

        assertThat(checkout.url().getHost()).isEqualTo("sandbox.mercadopago.com.br");
    }

    @Test
    void readsThePaymentFromTheApi() {
        respond(200, """
                {"id":987654321,"status":"approved","external_reference":"ref-1",
                 "date_approved":"2026-12-08T12:30:00.000-04:00","transaction_amount":14.9,
                 "currency_id":"BRL","live_mode":true}
                """);

        MercadoPagoPayment payment = gateway(true).payment("987654321");

        assertThat(requests.getFirst().method()).isEqualTo("GET");
        assertThat(requests.getFirst().path()).isEqualTo("/v1/payments/987654321");
        assertThat(payment.id()).isEqualTo("987654321");
        assertThat(payment.approved()).isTrue();
        assertThat(payment.externalReference()).isEqualTo("ref-1");
        assertThat(payment.approvedAt()).isEqualTo(Instant.parse("2026-12-08T16:30:00Z"));
        assertThat(payment.amount()).isEqualByComparingTo(new BigDecimal("14.90"));
        assertThat(payment.currency()).isEqualTo("BRL");
        assertThat(payment.liveMode()).isTrue();
    }

    @Test
    void aPaymentIdThatIsNotANumberNeverReachesTheApi() {
        assertThatThrownBy(() -> gateway(true).payment("../users/me"))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));

        assertThat(requests).isEmpty();
    }

    @Test
    void providerErrorsBecomeAGatewayError() {
        respond(401, "{\"message\":\"invalid access token\"}");

        assertThatThrownBy(() -> gateway(true).openSubscriptionCheckout(BillingCycle.MONTHLY))
                .isInstanceOfSatisfying(ApiException.class, exception -> {
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY);
                    assertThat(exception.getMessage()).doesNotContain("token");
                });
    }

    @Test
    void anUnknownPaymentIsNotFound() {
        respond(404, "{\"message\":\"Payment not found\"}");

        assertThatThrownBy(() -> gateway(true).payment("1"))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void doesNotStartWithoutTheAccessToken() {
        MercadoPagoProperties properties = properties(true);
        properties.setAccessToken("");

        assertThatThrownBy(() -> new MercadoPagoGateway(properties, json))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("MERCADOPAGO_ACCESS_TOKEN");
    }

    @Test
    void neverRenewsByItself() {
        MercadoPagoGateway gateway = gateway(true);

        assertThat(gateway.renews()).isFalse();
        assertThatThrownBy(() -> gateway.cancelSubscription("x"))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    private MercadoPagoGateway gateway(boolean liveMode) {
        return new MercadoPagoGateway(properties(liveMode), json);
    }

    private MercadoPagoProperties properties(boolean liveMode) {
        MercadoPagoProperties properties = new MercadoPagoProperties();
        properties.setEnabled(true);
        properties.setApiUrl(URI.create("http://127.0.0.1:" + server.getAddress().getPort()));
        properties.setAccessToken("APP_USR-token");
        properties.setSiteUrl(URI.create("https://gomo.example"));
        properties.setLiveMode(liveMode);

        return properties;
    }

    private void respond(int status, String response) {
        this.status = status;
        this.response = response;
    }

    private record Recorded(
            String method,
            String path,
            String authorization,
            String idempotencyKey,
            JsonNode body) {}
}
