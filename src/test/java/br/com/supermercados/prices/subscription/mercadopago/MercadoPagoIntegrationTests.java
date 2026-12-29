package br.com.supermercados.prices.subscription.mercadopago;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.net.URI;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.supermercados.prices.subscription.BillingCycle;
import br.com.supermercados.prices.subscription.PaymentGateway;
import br.com.supermercados.prices.support.PostgresTestDatabase;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "app.billing.mercadopago.enabled=true",
        "app.billing.mercadopago.access-token=TEST-not-used",
        "app.billing.mercadopago.site-url=https://gomo.example",
        "app.billing.mercadopago.live-mode=false"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MercadoPagoIntegrationTests {

    private static final String PASSWORD = "synthetic-test-password";
    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final BigDecimal MONTHLY = new BigDecimal("14.90");
    private static final BigDecimal ANNUAL = new BigDecimal("119.88");
    private static final AtomicLong PAYMENT_IDS = new AtomicLong(System.nanoTime() % 1_000_000_000L);

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;
    @MockitoBean private MercadoPagoGateway gateway;

    private String token;
    private UUID userId;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
    }

    @BeforeEach
    void account() throws Exception {
        when(gateway.available()).thenReturn(true);
        when(gateway.renews()).thenReturn(false);

        String email = UUID.randomUUID() + "@example.com";
        token = registerAndLogin(email);
        userId = jdbc.queryForObject("select id from app_users where email = ?", UUID.class, email);
        jdbc.update("update app_users set email_verified_at = now() where id = ?", userId);
    }

    @Test
    void anApprovedPaymentGivesOneMonthOfPremiumWithoutRenewal() throws Exception {
        String checkoutId = openCheckout(BillingCycle.MONTHLY);
        currentUser().andExpect(jsonPath("$.premium").value(false));

        Instant paidAt = Instant.now().truncatedTo(ChronoUnit.MILLIS).minusSeconds(5);
        String paymentId = payment("approved", checkoutId, paidAt, MONTHLY);

        webhook(paymentId).andExpect(status().isOk());

        currentUser().andExpect(jsonPath("$.premium").value(true))
                .andExpect(jsonPath("$.premiumSource").value("SUBSCRIPTION"));
        assertThat(paidUntil()).isEqualTo(paidAt.atZone(SAO_PAULO).plusMonths(1).toInstant());
        subscription().andExpect(jsonPath("$.renews").value(false))
                .andExpect(jsonPath("$.checkoutAvailable").value(true))
                .andExpect(jsonPath("$.checkoutRenews").value(false));
    }

    @Test
    void theSamePaymentCountsOnceAndPayingEarlyAddsAFullYear() throws Exception {
        String monthly = openCheckout(BillingCycle.MONTHLY);
        Instant paidAt = Instant.now().truncatedTo(ChronoUnit.MILLIS).minusSeconds(60);
        String first = payment("approved", monthly, paidAt, MONTHLY);

        webhook(first).andExpect(status().isOk());
        confirm(first).andExpect(status().isOk());
        webhook(first).andExpect(status().isOk());

        Instant afterMonth = paidUntil();
        assertThat(afterMonth).isEqualTo(paidAt.atZone(SAO_PAULO).plusMonths(1).toInstant());

        String annual = openCheckout(BillingCycle.ANNUAL);
        confirm(payment("approved", annual, Instant.now(), ANNUAL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.premium").value(true));

        assertThat(paidUntil()).isEqualTo(afterMonth.atZone(SAO_PAULO).plusYears(1).toInstant());
    }

    @Test
    void aPendingPixGrantsNothingUntilItIsApproved() throws Exception {
        String checkoutId = openCheckout(BillingCycle.MONTHLY);
        String paymentId = payment("pending", checkoutId, null, MONTHLY);

        webhook(paymentId).andExpect(status().isOk());
        currentUser().andExpect(jsonPath("$.premium").value(false));

        stub(paymentId, "approved", checkoutId, Instant.now(), MONTHLY);
        webhook(paymentId).andExpect(status().isOk());
        currentUser().andExpect(jsonPath("$.premium").value(true));
    }

    @Test
    void theWaitingPageLearnsThatThePixWasPaidEvenOnARenewal() throws Exception {
        webhook(payment("approved", openCheckout(BillingCycle.MONTHLY), Instant.now(), MONTHLY));

        String renewal = openCheckout(BillingCycle.MONTHLY);
        String paymentId = payment("pending", renewal, null, MONTHLY);
        webhook(paymentId).andExpect(status().isOk());
        checkoutStatus(renewal).andExpect(status().isOk()).andExpect(jsonPath("$.paid").value(false));

        stub(paymentId, "approved", renewal, Instant.now(), MONTHLY);
        webhook(paymentId).andExpect(status().isOk());

        checkoutStatus(renewal).andExpect(status().isOk()).andExpect(jsonPath("$.paid").value(true));
    }

    @Test
    void theCheckoutOfAnotherAccountStaysHidden() throws Exception {
        String checkoutId = openCheckout(BillingCycle.MONTHLY);
        token = registerAndLogin(UUID.randomUUID() + "@example.com");

        checkoutStatus(checkoutId).andExpect(status().isNotFound());
    }

    @Test
    void aRefundEndsThePremium() throws Exception {
        String checkoutId = openCheckout(BillingCycle.MONTHLY);
        String paymentId = payment("approved", checkoutId, Instant.now(), MONTHLY);
        webhook(paymentId).andExpect(status().isOk());
        currentUser().andExpect(jsonPath("$.premium").value(true));

        stub(paymentId, "refunded", checkoutId, Instant.now(), MONTHLY);
        webhook(paymentId).andExpect(status().isOk());

        currentUser().andExpect(jsonPath("$.premium").value(false));
    }

    @Test
    void foreignOrTamperedPaymentsGrantNothing() throws Exception {
        String checkoutId = openCheckout(BillingCycle.ANNUAL);

        webhook(payment("approved", checkoutId, Instant.now(), new BigDecimal("1.00"))).andExpect(status().isOk());
        webhook(payment("approved", UUID.randomUUID().toString(), Instant.now(), ANNUAL)).andExpect(status().isOk());
        webhook(payment("approved", null, Instant.now(), ANNUAL)).andExpect(status().isOk());

        String live = String.valueOf(PAYMENT_IDS.incrementAndGet());
        when(gateway.payment(live)).thenReturn(new MercadoPagoPayment(live, "approved", checkoutId, Instant.now(),
                ANNUAL, "BRL", true));
        webhook(live).andExpect(status().isOk());

        currentUser().andExpect(jsonPath("$.premium").value(false));
    }

    @Test
    void someoneElsesPaymentCannotBeConfirmedFromThisAccount() throws Exception {
        String foreignCheckout = UUID.randomUUID().toString();
        String paymentId = payment("approved", foreignCheckout, Instant.now(), MONTHLY);

        confirm(paymentId).andExpect(status().isNotFound());

        currentUser().andExpect(jsonPath("$.premium").value(false));
    }

    @Test
    void notificationsAboutOtherTopicsAreAcknowledged() throws Exception {
        mvc.perform(post(MercadoPagoGateway.WEBHOOK_PATH)
                        .param("type", "merchant_order")
                        .param("data.id", "123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"merchant_order\",\"data\":{\"id\":\"123\"}}"))
                .andExpect(status().isOk());
    }

    @Test
    void theNotificationBodyIsEnoughToFindThePayment() throws Exception {
        String checkoutId = openCheckout(BillingCycle.MONTHLY);
        String paymentId = payment("approved", checkoutId, Instant.now(), MONTHLY);

        mvc.perform(post(MercadoPagoGateway.WEBHOOK_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"action":"payment.updated","type":"payment","live_mode":false,"data":{"id":"%s"}}
                                """.formatted(paymentId)))
                .andExpect(status().isOk());

        currentUser().andExpect(jsonPath("$.premium").value(true));
    }

    private String openCheckout(BillingCycle cycle) throws Exception {
        String checkoutId = UUID.randomUUID().toString();
        URI url = URI.create("https://www.mercadopago.com.br/checkout/v1/redirect?pref_id=" + checkoutId);

        when(gateway.openSubscriptionCheckout(cycle)).thenReturn(new PaymentGateway.Checkout(checkoutId, url));

        mvc.perform(post("/api/v1/subscription/checkout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("billingCycle", cycle.name()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checkoutId").value(checkoutId))
                .andExpect(jsonPath("$.checkoutUrl").value(url.toString()));

        return checkoutId;
    }

    private String payment(
        String paymentStatus,
        String checkoutId,
        Instant approvedAt,
        BigDecimal amount) {

        String paymentId = String.valueOf(PAYMENT_IDS.incrementAndGet());

        stub(paymentId, paymentStatus, checkoutId, approvedAt, amount);

        return paymentId;
    }

    private void stub(
        String paymentId,
        String paymentStatus,
        String checkoutId,
        Instant approvedAt,
        BigDecimal amount) {

        when(gateway.payment(paymentId)).thenReturn(new MercadoPagoPayment(
            paymentId,
            paymentStatus,
            checkoutId,
            approvedAt,
            amount,
            "BRL",
            false));
    }

    private ResultActions webhook(String paymentId) throws Exception {
        return mvc.perform(post(MercadoPagoGateway.WEBHOOK_PATH)
                .param("type", "payment")
                .param("data.id", paymentId));
    }

    private ResultActions checkoutStatus(String checkoutId) throws Exception {
        return mvc.perform(get("/api/v1/subscription/checkout/{id}", checkoutId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private ResultActions confirm(String paymentId) throws Exception {
        return mvc.perform(post("/api/v1/subscription/mercadopago/confirm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("paymentId", paymentId))));
    }

    private Instant paidUntil() {
        return jdbc.queryForObject(
            "select premium_paid_until from app_users where id = ?",
            Timestamp.class,
            userId).toInstant();
    }

    private ResultActions currentUser() throws Exception {
        return mvc.perform(get("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    private ResultActions subscription() throws Exception {
        return mvc.perform(get("/api/v1/subscription").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    private String registerAndLogin(String email) throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                            "name", "Pessoa sintética",
                            "email", email,
                            "password", PASSWORD))))
                .andExpect(status().isAccepted());

        byte[] response = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        return json.readTree(response).path("accessToken").asString();
    }
}
