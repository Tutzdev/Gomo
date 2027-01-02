package br.com.supermercados.prices.collection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class CollectionSchedulerTest {

    private static final String REFUSED = "Fonte respondeu HTTP 403 em services.vipcommerce.com.br/api-admin";

    private final CollectionCoordinator coordinator = mock(CollectionCoordinator.class);
    private final MovableClock clock = new MovableClock(Instant.parse("2026-12-02T09:00:00Z"));

    @Test
    void scheduledRefreshPreservesTheExistingCatalog() {
        scheduler(true, true).collectDaily();

        verify(coordinator).refreshExistingExcept(Set.of());
        verify(coordinator, never()).collectAllExcept(any());
    }

    @Test
    void disabledScheduleDoesNotContactSources() {
        scheduler(false, true).collectDaily();

        verifyNoInteractions(coordinator);
    }

    @Test
    void fullImportRequiresAnExplicitConfigurationChange() {
        scheduler(true, false).collectDaily();

        verify(coordinator).collectAllExcept(Set.of());
        verify(coordinator, never()).refreshExistingExcept(any());
    }

    @Test
    void weeklyImportBringsInProductsTheMarketsLaunched() {
        scheduler(true, true).importNewProducts();

        verify(coordinator).collectAllExcept(Set.of());
        verify(coordinator, never()).refreshExistingExcept(any());
    }

    @Test
    void aSourceThatRefusedTheWeeklyImportSkipsTheRestOfTheDay() {
        when(coordinator.collectAllExcept(Set.of())).thenReturn(List.of(
            run("bramil_barra_mansa_centro", CollectionStatus.FAILED, REFUSED)));

        CollectionScheduler scheduler = scheduler(true, true);
        clock.advance(Duration.ofHours(-3));

        scheduler.importNewProducts();
        clock.advance(Duration.ofHours(3));
        scheduler.collectDaily();

        verify(coordinator).refreshExistingExcept(Set.of("bramil_barra_mansa_centro"));
        verify(coordinator, never()).refreshExistingExcept(Set.of());
    }

    @Test
    void aMarketThatFailedGetsOneMoreTryAfterTheRound() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("pame_santo_agostinho", CollectionStatus.FAILED, "tempo esgotado"),
            run("nagumo_ponte_alta", CollectionStatus.SUCCESS, null)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        scheduler.retryFailed();
        scheduler.retryFailed();

        verify(coordinator, times(1)).refreshExisting("pame_santo_agostinho");
        verify(coordinator, never()).refreshExisting("nagumo_ponte_alta");
    }

    @Test
    void aMarketWithAShortCatalogGetsOneMoreTryAfterTheRound() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("atacadao_sao_geraldo_online", CollectionStatus.PARTIAL, "Catálogo curto: 947 itens, contra até 4873 nos últimos dias."),
            run("atacadao_resende_online", CollectionStatus.PARTIAL, "Categoria /mercearia incompleta")));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        scheduler.retryFailed();
        scheduler.retryFailed();

        verify(coordinator, times(1)).refreshExisting("atacadao_sao_geraldo_online");
        verify(coordinator, never()).refreshExisting("atacadao_resende_online");
    }

    @Test
    void noRetryWhenEveryMarketWasCollected() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("nagumo_ponte_alta", CollectionStatus.SUCCESS, null)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        scheduler.retryFailed();

        verify(coordinator, times(1)).refreshExistingExcept(Set.of());
        verify(coordinator, never()).refreshExisting("nagumo_ponte_alta");
    }

    @Test
    void aSourceThatRefusesAccessIsNotRetriedAfterTheRound() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("bramil_barra_mansa_centro", CollectionStatus.FAILED, REFUSED)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        scheduler.retryFailed();

        verify(coordinator, never()).refreshExisting("bramil_barra_mansa_centro");
    }

    @Test
    void aSourceThatRefusesAccessIsTriedOnlyOnceADay() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("bramil_barra_mansa_centro", CollectionStatus.FAILED, REFUSED)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        clock.advance(Duration.ofHours(6));
        scheduler.collectDaily();
        clock.advance(Duration.ofHours(6));
        scheduler.collectDaily();

        verify(coordinator, times(1)).refreshExistingExcept(Set.of());
        verify(coordinator, times(2)).refreshExistingExcept(Set.of("bramil_barra_mansa_centro"));
    }

    @Test
    void aSourceThatRefusedAccessIsTriedAgainTheNextDay() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(List.of(
            run("bramil_barra_mansa_centro", CollectionStatus.FAILED, REFUSED)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        clock.advance(Duration.ofDays(1));
        scheduler.collectDaily();

        verify(coordinator, times(2)).refreshExistingExcept(Set.of());
    }

    @Test
    void aSourceThatAnswersAgainIsCollectedInEveryRound() {
        when(coordinator.refreshExistingExcept(Set.of())).thenReturn(
            List.of(run("bramil_barra_mansa_centro", CollectionStatus.FAILED, REFUSED)),
            List.of(run("bramil_barra_mansa_centro", CollectionStatus.SUCCESS, null)));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        clock.advance(Duration.ofDays(1));
        scheduler.collectDaily();
        clock.advance(Duration.ofHours(6));
        scheduler.collectDaily();

        verify(coordinator, times(3)).refreshExistingExcept(Set.of());
    }

    @Test
    void aSourceCollectedOnceADayOnlyJoinsTheFirstRoundOfTheDay() {
        when(coordinator.collectedOnceADay()).thenReturn(Set.of("spani_resende"));

        CollectionScheduler scheduler = scheduler(true, true);

        scheduler.collectDaily();
        clock.advance(Duration.ofHours(6));
        scheduler.collectDaily();
        clock.advance(Duration.ofHours(6));
        scheduler.collectDaily();
        clock.advance(Duration.ofHours(12));
        scheduler.collectDaily();

        verify(coordinator, times(2)).refreshExistingExcept(Set.of());
        verify(coordinator, times(2)).refreshExistingExcept(Set.of("spani_resende"));
    }

    @Test
    void weeklyImportRespectsTheDisabledSchedule() {
        scheduler(false, true).importNewProducts();

        verifyNoInteractions(coordinator);
    }

    private CollectionScheduler scheduler(boolean enabled, boolean existingOnly) {
        return new CollectionScheduler(
            coordinator,
            enabled,
            existingOnly,
            clock,
            "America/Sao_Paulo");
    }

    private static CollectionRunResponse run(String code, CollectionStatus status, String error) {
        return new CollectionRunResponse(
            null,
            code,
            null,
            null,
            null,
            null,
            Instant.EPOCH,
            Instant.EPOCH,
            status,
            0,
            0,
            0,
            0,
            0,
            error,
            0,
            0,
            0,
            0,
            null);
    }

    private static final class MovableClock extends Clock {

        private Instant now;

        MovableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
