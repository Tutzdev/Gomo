package br.com.supermercados.prices.subscription.mercadopago;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.subscription.BillingCycle;
import br.com.supermercados.prices.subscription.PaymentGateway;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class MercadoPagoGateway implements PaymentGateway {

    static final String WEBHOOK_PATH = "/api/v1/billing/mercadopago/webhook";

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoGateway.class);
    private static final Pattern PAYMENT_ID = Pattern.compile("\\d{1,30}");
    private static final Duration PIX_LIFETIME = Duration.ofHours(1);
    private static final DateTimeFormatter EXPIRATION = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx");
    private static final String UNAVAILABLE = "O pagamento online está indisponível agora. Tente de novo em instantes.";

    private final MercadoPagoProperties properties;
    private final ObjectMapper json;
    private final Clock clock;
    private final HttpClient client;

    public MercadoPagoGateway(MercadoPagoProperties properties, ObjectMapper json, Clock clock) {
        properties.validate();
        this.properties = properties;
        this.json = json;
        this.clock = clock;
        this.client = HttpClient.newBuilder().connectTimeout(properties.getConnectTimeout()).build();
    }

    @Override
    public boolean available() {
        return properties.isEnabled();
    }

    @Override
    public boolean renews() {
        return false;
    }

    @Override
    public Checkout openSubscriptionCheckout(BillingCycle cycle) {
        requireAvailable();

        String reference = UUID.randomUUID().toString();
        URI plans = site("/assinar").build().toUri();
        URI paid = site("/assinar").queryParam("pagamento", "concluido").build().toUri();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("items", List.of(item(cycle)));
        body.put("external_reference", reference);
        body.put("back_urls", Map.of(
            "success", paid.toString(),
            "pending", paid.toString(),
            "failure", plans.toString()));
        body.put("auto_return", "approved");
        body.put("notification_url", webhookUrl());
        body.put("statement_descriptor", "GOMO");
        body.put("payment_methods", Map.of(
            "excluded_payment_types", List.of(Map.of("id", "ticket"), Map.of("id", "bank_transfer")),
            "installments", 1));

        JsonNode preference = send(post("/checkout/preferences", body, reference), "/checkout/preferences");
        String url = checkoutUrl(preference);

        if (!url.startsWith("https://")) {
            log.error("Mercado Pago devolveu uma preferência sem URL de pagamento");
            throw new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        }

        return new Checkout(reference, URI.create(url));
    }

    @Override
    public void cancelSubscription(String subscriptionId) {
        throw new ApiException(HttpStatus.CONFLICT, "O pagamento do Premium não renova sozinho; não há o que cancelar.");
    }

    MercadoPagoPayment openPix(BillingCycle cycle, String payerEmail) {
        requireAvailable();

        String reference = UUID.randomUUID().toString();
        OffsetDateTime expiresAt = clock.instant().plus(PIX_LIFETIME).atOffset(ZoneOffset.UTC);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("transaction_amount", properties.price(cycle));
        body.put("description", title(cycle));
        body.put("payment_method_id", "pix");
        body.put("external_reference", reference);
        body.put("notification_url", webhookUrl());
        body.put("date_of_expiration", EXPIRATION.format(expiresAt));
        body.put("payer", Map.of("email", payerEmail));

        MercadoPagoPayment payment = read(send(post("/v1/payments", body, reference), "/v1/payments"));

        if (payment.pix() == null) {
            log.error("Mercado Pago devolveu um Pix sem QR code");
            throw new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        }

        return payment;
    }

    MercadoPagoPayment payment(String paymentId) {
        requireAvailable();

        if (paymentId == null || !PAYMENT_ID.matcher(paymentId).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Pagamento inválido.");
        }

        String path = "/v1/payments/" + paymentId;

        return read(send(get(path), "/v1/payments"));
    }

    private static MercadoPagoPayment read(JsonNode payment) {
        return new MercadoPagoPayment(
            payment.path("id").asString(""),
            payment.path("status").asString(""),
            text(payment, "external_reference"),
            instant(text(payment, "date_approved")),
            amount(payment.path("transaction_amount")),
            payment.path("currency_id").asString(""),
            payment.path("live_mode").asBoolean(false),
            pixCode(payment));
    }

    private static MercadoPagoPayment.PixCode pixCode(JsonNode payment) {
        JsonNode transaction = payment.path("point_of_interaction").path("transaction_data");
        String copyPaste = text(transaction, "qr_code");
        String imageBase64 = text(transaction, "qr_code_base64");

        if (copyPaste == null || imageBase64 == null) {return null;}

        return new MercadoPagoPayment.PixCode(
            copyPaste,
            imageBase64,
            instant(text(payment, "date_of_expiration")));
    }

    private Map<String, Object> item(BillingCycle cycle) {
        boolean annual = cycle == BillingCycle.ANNUAL;

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", annual ? "gomo-premium-anual" : "gomo-premium-mensal");
        item.put("title", title(cycle));
        item.put("description", "Acesso ao Gomo Premium, sem renovação automática");
        item.put("quantity", 1);
        item.put("currency_id", "BRL");
        item.put("unit_price", properties.price(cycle));

        return item;
    }

    private static String title(BillingCycle cycle) {
        return cycle == BillingCycle.ANNUAL ? "Gomo Premium por 1 ano" : "Gomo Premium por 1 mês";
    }

    private String webhookUrl() {
        return site(WEBHOOK_PATH).queryParam("source_news", "webhooks").build().toUriString();
    }

    private String checkoutUrl(JsonNode preference) {
        String sandbox = preference.path("sandbox_init_point").asString("");

        if (!properties.isLiveMode() && !sandbox.isBlank()) {return sandbox;}

        return preference.path("init_point").asString("");
    }

    private UriComponentsBuilder site(String path) {
        return UriComponentsBuilder.fromUri(properties.getSiteUrl()).path(path);
    }

    private void requireAvailable() {
        if (!available()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "O pagamento online ainda não está disponível.");
        }
    }

    private HttpRequest post(String path, Object body, String idempotencyKey) {
        return request(path)
                .header("Content-Type", "application/json")
                .header("X-Idempotency-Key", idempotencyKey)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
    }

    private HttpRequest get(String path) {
        return request(path).GET().build();
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(properties.getApiUrl() + path))
                .timeout(properties.getRequestTimeout())
                .header("Authorization", "Bearer " + properties.getAccessToken())
                .header("Accept", "application/json");
    }

    private JsonNode send(HttpRequest request, String endpoint) {
        HttpResponse<String> response;

        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            log.error("Mercado Pago {} sem resposta: {}", endpoint, exception.getClass().getSimpleName());
            throw new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, UNAVAILABLE);
        }

        if (response.statusCode() == 404) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Pagamento não encontrado.");
        }

        if (response.statusCode() / 100 != 2) {
            log.error("Mercado Pago {} respondeu {}", endpoint, response.statusCode());
            throw new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        }

        try {
            return json.readTree(response.body());
        } catch (JacksonException exception) {
            log.error("Mercado Pago {} respondeu algo que não é JSON", endpoint);
            throw new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        }
    }

    private static String text(JsonNode node, String field) {
        String value = node.path(field).asString("");

        return value.isBlank() ? null : value;
    }

    private static BigDecimal amount(JsonNode node) {
        return node.isNumber() ? node.decimalValue() : null;
    }

    private static Instant instant(String value) {
        if (value == null) {return null;}

        try {
            return OffsetDateTime.parse(value).toInstant();
        } catch (DateTimeParseException exception) {
            return null;
        }
    }
}
