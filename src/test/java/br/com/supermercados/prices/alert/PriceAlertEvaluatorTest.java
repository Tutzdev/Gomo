package br.com.supermercados.prices.alert;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.supermercados.prices.price.PriceFixtures;
import br.com.supermercados.prices.price.PricePolicy;
import br.com.supermercados.prices.price.PriceRecord;
import br.com.supermercados.prices.price.PriceRecordRepository;
import br.com.supermercados.prices.store.Store;
import br.com.supermercados.prices.store.StoreService;
import br.com.supermercados.prices.user.User;
import br.com.supermercados.prices.subscription.PremiumAccess;
import br.com.supermercados.prices.user.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceAlertEvaluatorTest {

    private static final Instant NOW = Instant.parse("2026-09-15T12:00:00Z");

    @Mock private PriceAlertRepository alerts;
    @Mock private AlertNotificationRepository notifications;
    @Mock private PriceRecordRepository prices;
    @Mock private StoreService stores;
    @Mock private Store store;
    @Mock private UserRepository users;

    private PriceAlertEvaluator evaluator;
    private User premiumOwner;

    @BeforeEach
    void setUp() {
        evaluator = new PriceAlertEvaluator(alerts, notifications, prices, stores,
                new PricePolicy(Duration.ofDays(2)), users, new PremiumAccess(), Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofDays(1), Duration.ofHours(1));
        premiumOwner = new User("Conta Premium", "premium@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        premiumOwner.activateSubscription(NOW.minusSeconds(3600));
    }

    @Test
    void reprocessingTheSameQualifyingPriceDoesNotDuplicateNotification() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = PriceFixtures.regular(productId, storeId, "8.00", NOW.minusSeconds(30));
        PriceAlert alert = new PriceAlert(userId,
                new CreatePriceAlertRequest(productId, cityId, new BigDecimal("10.00")), NOW.minusSeconds(60));
        when(prices.findById(record.getId())).thenReturn(Optional.of(record));
        when(stores.requireStore(storeId)).thenReturn(store);
        when(store.getCityId()).thenReturn(cityId);
        when(alerts.findActiveForEvaluation(productId, storeId, cityId)).thenReturn(List.of(alert));
        when(notifications.insertIfAbsent(any(), eq(userId), eq(alert.getId()), eq(record.getId()),
                eq(storeId), eq(new BigDecimal("8.00")), eq(NOW))).thenReturn(1);

        evaluator.evaluate(record.getId());
        evaluator.evaluate(record.getId());

        verify(notifications, times(1)).insertIfAbsent(any(), eq(userId), eq(alert.getId()),
                eq(record.getId()), eq(storeId), eq(new BigDecimal("8.00")), eq(NOW));
    }

    @Test
    void freeAlertNotifiedEarlierTodayWaitsForTheNextDay() {
        User freeUser = new User("Conta grátis", "gratis@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        PriceRecord record = alertScenario(freeUser);

        evaluator.evaluate(record.getId());

        verify(notifications, never()).insertIfAbsent(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void premiumAlertNotifiesAgainOnTheNextCollection() {
        User premiumUser = new User("Conta Premium", "premium@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        premiumUser.activateSubscription(NOW.minusSeconds(3600));
        PriceRecord record = alertScenario(premiumUser);

        evaluator.evaluate(record.getId());

        verify(notifications, times(1)).insertIfAbsent(any(), eq(premiumUser.getId()), any(), eq(record.getId()),
                any(), eq(new BigDecimal("8.00")), eq(NOW));
    }

    @Test
    void promotionCollectedAgainAtTheSamePriceDoesNotNotifyAgain() {
        User premiumUser = new User("Conta Premium", "premium@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        premiumUser.activateSubscription(NOW.minusSeconds(3600));
        PriceRecord record = alertScenario(premiumUser, "9.00", Duration.ofHours(5));

        evaluator.evaluate(record.getId());

        verify(notifications, never()).insertIfAbsent(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void priceStillThereAWeekLaterGetsOneReminder() {
        User freeUser = new User("Conta grátis", "gratis@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        PriceRecord sixDaysLater = alertScenario(freeUser, "9.00", Duration.ofDays(6));
        evaluator.evaluate(sixDaysLater.getId());
        verify(notifications, never()).insertIfAbsent(any(), any(), any(), any(), any(), any(), any());

        PriceRecord aWeekLater = alertScenario(freeUser, "9.00", Duration.ofDays(7));
        evaluator.evaluate(aWeekLater.getId());
        verify(notifications, times(1)).insertIfAbsent(any(), any(), any(), eq(aWeekLater.getId()), any(),
                eq(new BigDecimal("9.00")), eq(NOW));
    }

    @Test
    void belowAverageAlertFiresWhenThePriceIsTheChosenPercentageUnderTheUsualPrice() {
        UUID productId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = belowAverageScenario(productId, cityId, storeId, "8.50");
        PriceAlert twentyPercent = belowAverageAlert(productId, cityId, 20);
        PriceAlert tenPercent = belowAverageAlert(productId, cityId, 10);
        when(alerts.findActiveForEvaluation(productId, storeId, cityId)).thenReturn(List.of(twentyPercent, tenPercent));
        // Today in São Paulo is 2026-09-15: the 30 days before it, leaving today out.
        when(prices.findDailyLowestAverage(productId, cityId, LocalDate.parse("2026-08-16"),
                LocalDate.parse("2026-09-15"), 7)).thenReturn(Optional.of(new BigDecimal("10.00")));
        when(notifications.insertIfAbsent(any(), any(), eq(tenPercent.getId()), eq(record.getId()), eq(storeId),
                eq(new BigDecimal("8.50")), eq(NOW))).thenReturn(1);

        evaluator.evaluate(record.getId());

        verify(notifications, never()).insertIfAbsent(any(), any(), eq(twentyPercent.getId()), any(), any(), any(),
                any());
        verify(notifications, times(1)).insertIfAbsent(any(), any(), eq(tenPercent.getId()), eq(record.getId()),
                eq(storeId), eq(new BigDecimal("8.50")), eq(NOW));
        verify(prices, times(1)).findDailyLowestAverage(any(), any(), any(), any(), eq(7));
    }

    @Test
    void belowAverageAlertStaysQuietWhileThereIsNotEnoughHistory() {
        UUID productId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = belowAverageScenario(productId, cityId, storeId, "1.00");
        when(alerts.findActiveForEvaluation(productId, storeId, cityId))
                .thenReturn(List.of(belowAverageAlert(productId, cityId, 5)));
        when(prices.findDailyLowestAverage(any(), any(), any(), any(), eq(7))).thenReturn(Optional.empty());

        evaluator.evaluate(record.getId());

        verify(notifications, never()).insertIfAbsent(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void belowAverageAlertStaysQuietOnceThePremiumEnds() {
        UUID productId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = PriceFixtures.regular(productId, storeId, "1.00", NOW.minusSeconds(30));
        when(prices.findById(record.getId())).thenReturn(Optional.of(record));
        when(stores.requireStore(storeId)).thenReturn(store);
        when(store.getCityId()).thenReturn(cityId);
        User freeOwner = new User("Conta grátis", "gratis@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        when(alerts.findActiveForEvaluation(productId, storeId, cityId)).thenReturn(List.of(new PriceAlert(freeOwner.getId(),
                CreatePriceAlertRequest.belowAverage(productId, cityId, 10), NOW.minus(Duration.ofDays(2)))));
        when(users.findAllById(any())).thenReturn(List.of(freeOwner));

        evaluator.evaluate(record.getId());

        verify(prices, never()).findDailyLowestAverage(any(), any(), any(), any(), eq(7));
        verify(notifications, never()).insertIfAbsent(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void eachAlertIsMeasuredAgainstTheUsualPriceOfItsOwnCity() {
        UUID productId = UUID.randomUUID();
        UUID storeCity = UUID.randomUUID();
        UUID deliveryCity = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = belowAverageScenario(productId, storeCity, storeId, "8.50");
        PriceAlert atTheStoreCity = belowAverageAlert(productId, storeCity, 10);
        PriceAlert atTheDeliveryCity = belowAverageAlert(productId, deliveryCity, 10);
        when(alerts.findActiveForEvaluation(productId, storeId, storeCity))
                .thenReturn(List.of(atTheStoreCity, atTheDeliveryCity));
        when(prices.findDailyLowestAverage(any(), eq(storeCity), any(), any(), eq(7)))
                .thenReturn(Optional.of(new BigDecimal("8.60")));
        when(prices.findDailyLowestAverage(any(), eq(deliveryCity), any(), any(), eq(7)))
                .thenReturn(Optional.of(new BigDecimal("10.00")));
        when(notifications.insertIfAbsent(any(), any(), eq(atTheDeliveryCity.getId()), eq(record.getId()), eq(storeId),
                eq(new BigDecimal("8.50")), eq(NOW))).thenReturn(1);

        evaluator.evaluate(record.getId());

        verify(notifications, never()).insertIfAbsent(any(), any(), eq(atTheStoreCity.getId()), any(), any(), any(),
                any());
        verify(notifications, times(1)).insertIfAbsent(any(), any(), eq(atTheDeliveryCity.getId()), any(), any(),
                any(), any());
    }

    @Test
    void targetPriceAlertsNeverLoadTheUsualPrice() {
        User premiumUser = new User("Conta Premium", "premium@example.test", "not-used-by-test", NOW.minusSeconds(3600));
        premiumUser.activateSubscription(NOW.minusSeconds(3600));
        PriceRecord record = alertScenario(premiumUser);

        evaluator.evaluate(record.getId());

        verify(prices, never()).findDailyLowestAverage(any(), any(), any(), any(), eq(7));
    }

    private PriceRecord belowAverageScenario(UUID productId, UUID cityId, UUID storeId, String price) {
        PriceRecord record = PriceFixtures.regular(productId, storeId, price, NOW.minusSeconds(30));
        when(prices.findById(record.getId())).thenReturn(Optional.of(record));
        when(stores.requireStore(storeId)).thenReturn(store);
        when(store.getCityId()).thenReturn(cityId);
        when(users.findAllById(any())).thenReturn(List.of(premiumOwner));
        return record;
    }

    private PriceAlert belowAverageAlert(UUID productId, UUID cityId, int discountPercent) {
        return new PriceAlert(premiumOwner.getId(), CreatePriceAlertRequest.belowAverage(productId, cityId,
                discountPercent), NOW.minus(Duration.ofDays(2)));
    }

    /** An alert notified at R$ 9,00 five hours ago, before a lower qualifying price of R$ 8,00 arrives. */
    private PriceRecord alertScenario(User owner) {
        return alertScenario(owner, "8.00", Duration.ofHours(5));
    }

    private PriceRecord alertScenario(User owner, String newPrice, Duration notifiedAgo) {
        UUID productId = UUID.randomUUID();
        UUID cityId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        PriceRecord record = PriceFixtures.regular(productId, storeId, newPrice, NOW.minusSeconds(30));
        PriceAlert alert = new PriceAlert(owner.getId(),
                new CreatePriceAlertRequest(productId, cityId, new BigDecimal("10.00")), NOW.minus(Duration.ofDays(10)));
        alert.markNotified(NOW.minus(notifiedAgo), new BigDecimal("9.00"));
        when(prices.findById(record.getId())).thenReturn(Optional.of(record));
        when(stores.requireStore(storeId)).thenReturn(store);
        when(store.getCityId()).thenReturn(cityId);
        when(alerts.findActiveForEvaluation(productId, storeId, cityId)).thenReturn(List.of(alert));
        when(users.findAllById(any())).thenReturn(List.of(owner));
        return record;
    }
}
