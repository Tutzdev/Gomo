package br.com.supermercados.prices.subscription;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.user.User;
import br.com.supermercados.prices.user.UserRepository;

@Service
public class PaidSubscriptionService {

    static final Duration RENEWAL_GRACE = Duration.ofDays(3);

    private static final Logger log = LoggerFactory.getLogger(PaidSubscriptionService.class);
    private static final String UNAVAILABLE = "O pagamento online ainda não está disponível.";

    private final List<PaymentGateway> gateways;
    private final UserRepository users;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public PaidSubscriptionService(
        List<PaymentGateway> gateways,
        UserRepository users,
        JdbcTemplate jdbc,
        Clock clock) {

        if (gateways.stream().filter(PaymentGateway::available).count() > 1) {
            throw new IllegalStateException("Ligue só um meio de pagamento: AbacatePay ou Mercado Pago");
        }

        this.gateways = List.copyOf(gateways);
        this.users = users;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public boolean checkoutAvailable() {
        return activeGateway().isPresent();
    }

    public boolean checkoutRenews() {
        return activeGateway().map(PaymentGateway::renews).orElse(false);
    }

    public CheckoutResponse startCheckout(UUID userId, BillingCycle cycle) {
        PaymentGateway gateway = requireGateway();

        User user = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));

        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Confirme seu e-mail antes de assinar.");
        }

        if (gateway.renews() && activeSubscriptionId(userId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Sua conta já tem uma assinatura ativa.");
        }

        PaymentGateway.Checkout checkout = gateway.openSubscriptionCheckout(cycle);

        jdbc.update(
            "INSERT INTO billing_checkouts (id, user_id, billing_cycle, created_at) VALUES (?, ?, ?, ?)",
            checkout.id(),
            userId,
            cycle.name(),
            Timestamp.from(clock.instant()));

        return new CheckoutResponse(checkout.id(), checkout.url());
    }

    public void cancel(UUID userId) {
        String subscriptionId = activeSubscriptionId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "Não há assinatura ativa para cancelar."));

        requireGateway().cancelSubscription(subscriptionId);
        markCancelled(subscriptionId, clock.instant());
    }

    public void cancelBeforeAccountDeletion(UUID userId) {
        activeSubscriptionId(userId).ifPresent(subscriptionId -> {
            requireGateway().cancelSubscription(subscriptionId);
            markCancelled(subscriptionId, clock.instant());
        });
    }

    public Optional<String> activeSubscriptionId(UUID userId) {
        List<String> ids = jdbc.queryForList("""
                SELECT id FROM billing_subscriptions WHERE user_id = ? AND status = 'ACTIVE'
                ORDER BY created_at DESC
                """, String.class, userId);

        return ids.stream().findFirst();
    }

    public boolean ownsCheckout(UUID userId, String checkoutId) {
        Integer count = jdbc.queryForObject(
            "SELECT count(*) FROM billing_checkouts WHERE id = ? AND user_id = ?",
            Integer.class,
            checkoutId,
            userId);

        return count != null && count > 0;
    }

    public CheckoutStatusResponse checkoutStatus(UUID userId, String checkoutId) {
        List<Boolean> paid = jdbc.queryForList(
            "SELECT paid_at IS NOT NULL FROM billing_checkouts WHERE id = ? AND user_id = ?",
            Boolean.class,
            checkoutId,
            userId);

        return paid.stream()
                .findFirst()
                .map(CheckoutStatusResponse::new)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pagamento não encontrado."));
    }

    @Transactional
    public void apply(PaymentEvent event) {
        Instant now = clock.instant();

        int fresh = jdbc.update("""
                INSERT INTO billing_webhook_events (id, event_type, received_at) VALUES (?, ?, ?)
                ON CONFLICT DO NOTHING
                """, event.id(), event.type().name(), Timestamp.from(now));

        if (fresh == 0) {return;}

        switch (event.type()) {
            case SUBSCRIPTION_STARTED -> started(event, now);
            case SUBSCRIPTION_RENEWED -> renewed(event, now);
            case SUBSCRIPTION_CANCELLED -> cancelled(event, now);
            case PAYMENT_FAILED -> log.warn("Renovação recusada na assinatura {}; o provedor tenta de novo",
                    event.subscriptionId());
            case PAYMENT_APPROVED -> paid(event, now);
            case PAYMENT_REVERSED -> reversed(event, now);
            case OTHER -> {}
        }
    }

    private Optional<PaymentGateway> activeGateway() {
        return gateways.stream().filter(PaymentGateway::available).findFirst();
    }

    private PaymentGateway requireGateway() {
        return activeGateway().orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE, UNAVAILABLE));
    }

    private void started(PaymentEvent event, Instant now) {
        if (event.subscriptionId() == null) {
            log.warn("Assinatura iniciada sem id no evento {}", event.id());
            return;
        }

        findCheckout(event).ifPresent(owner -> {
            BillingCycle cycle = event.cycle() == null ? owner.cycle() : event.cycle();

            jdbc.update("""
                    INSERT INTO billing_subscriptions (id, user_id, billing_cycle, status, created_at, updated_at)
                    VALUES (?, ?, ?, 'ACTIVE', ?, ?)
                    ON CONFLICT (id) DO NOTHING
                    """,
                event.subscriptionId(),
                owner.userId(),
                cycle.name(),
                Timestamp.from(now),
                Timestamp.from(now));

            extend(owner.userId(), cycle, event.paidAt(), now);
            markPaid(event.checkoutId(), now);
        });
    }

    private void renewed(PaymentEvent event, Instant now) {
        findSubscription(event).ifPresent(owner -> extend(owner.userId(),
                event.cycle() == null ? owner.cycle() : event.cycle(), event.paidAt(), now));
    }

    private void cancelled(PaymentEvent event, Instant now) {
        findSubscription(event).ifPresent(owner -> {
            markCancelled(event.subscriptionId(), now);

            if (event.paymentsExhausted()) {
                requireUser(owner.userId()).endPaidPremium(now);
            }
        });
    }

    private void paid(PaymentEvent event, Instant now) {
        findCheckout(event).ifPresent(owner -> {
            User user = requireUser(owner.userId());
            Instant paidAt = paidAtOrNow(event.paidAt(), now);
            Instant current = user.getPremiumPaidUntil();
            Instant start = current != null && current.isAfter(paidAt) ? current : paidAt;

            user.extendPaidPremium(plusCycle(start, owner.cycle()), now);
            markPaid(event.checkoutId(), now);
        });
    }

    private void reversed(PaymentEvent event, Instant now) {
        findCheckout(event).ifPresent(owner -> {
            log.warn("Pagamento do checkout {} estornado; o Premium da conta termina agora", event.checkoutId());
            requireUser(owner.userId()).endPaidPremium(now);
        });
    }

    private Optional<Owner> findCheckout(PaymentEvent event) {
        if (event.checkoutId() == null) {
            log.warn("Evento {} sem checkout", event.id());
            return Optional.empty();
        }

        List<Owner> checkouts = jdbc.query("SELECT user_id, billing_cycle FROM billing_checkouts WHERE id = ?",
                (row, index) -> new Owner(row.getObject("user_id", UUID.class),
                        BillingCycle.valueOf(row.getString("billing_cycle"))), event.checkoutId());

        if (checkouts.isEmpty()) {
            log.warn("Checkout {} do evento {} não foi aberto pelo Gomo", event.checkoutId(), event.id());
        }

        return checkouts.stream().findFirst();
    }

    private Optional<Owner> findSubscription(PaymentEvent event) {
        if (event.subscriptionId() == null) {return Optional.empty();}

        List<Owner> owners = jdbc.query("SELECT user_id, billing_cycle FROM billing_subscriptions WHERE id = ?",
                (row, index) -> new Owner(row.getObject("user_id", UUID.class),
                        BillingCycle.valueOf(row.getString("billing_cycle"))), event.subscriptionId());

        if (owners.isEmpty()) {
            log.warn("Assinatura {} do evento {} não é conhecida pelo Gomo", event.subscriptionId(), event.id());
        }

        return owners.stream().findFirst();
    }

    private void extend(
        UUID userId,
        BillingCycle cycle,
        Instant paidAt,
        Instant now) {

        Instant until = plusCycle(paidAtOrNow(paidAt, now), cycle).plus(RENEWAL_GRACE);

        requireUser(userId).extendPaidPremium(until, now);
    }

    private static Instant paidAtOrNow(Instant paidAt, Instant now) {
        return paidAt == null || paidAt.isAfter(now) ? now : paidAt;
    }

    private static Instant plusCycle(Instant start, BillingCycle cycle) {
        ZonedDateTime local = start.atZone(FreePlan.BILLING_ZONE);

        return (cycle == BillingCycle.ANNUAL ? local.plusYears(1) : local.plusMonths(1)).toInstant();
    }

    private void markPaid(String checkoutId, Instant now) {
        jdbc.update("UPDATE billing_checkouts SET paid_at = ? WHERE id = ?", Timestamp.from(now), checkoutId);
    }

    private void markCancelled(String subscriptionId, Instant now) {
        jdbc.update("""
                UPDATE billing_subscriptions SET status = 'CANCELLED', cancelled_at = ?, updated_at = ?
                WHERE id = ? AND status = 'ACTIVE'
                """, Timestamp.from(now), Timestamp.from(now), subscriptionId);
    }

    private User requireUser(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new IllegalStateException("Assinatura sem conta"));
    }

    private record Owner(UUID userId, BillingCycle cycle) {}
}
