package br.com.supermercados.prices.collection;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CollectionScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(CollectionScheduler.class);
    private static final Pattern ACCESS_REFUSED = Pattern.compile("HTTP 40[13]\\b");

    private final CollectionCoordinator coordinator;
    private final boolean enabled;
    private final boolean existingOnly;
    private final Clock clock;
    private final ZoneId zone;
    private final Set<String> failedInLastRound = ConcurrentHashMap.newKeySet();
    private final Map<String, LocalDate> refusedOn = new ConcurrentHashMap<>();
    private final AtomicReference<LocalDate> lastRoundOn = new AtomicReference<>();

    public CollectionScheduler(
        CollectionCoordinator coordinator,
        @Value("${app.collection.enabled:true}") boolean enabled,
        @Value("${app.collection.existing-only:true}") boolean existingOnly,
        Clock clock,
        @Value("${app.collection.zone:America/Sao_Paulo}") String zone) {

        this.coordinator = coordinator;
        this.enabled = enabled;
        this.existingOnly = existingOnly;
        this.clock = clock;
        this.zone = ZoneId.of(zone);
    }

    @Scheduled(
            cron = "${app.collection.cron:0 0 6,12,18 * * *}",
            zone = "${app.collection.zone:America/Sao_Paulo}")
    public void collectDaily() {
        if (!enabled || coordinator.isRunning()) {return;}

        LocalDate today = today();
        Set<String> skipped = skippedOn(today);

        if (!skipped.isEmpty()) {
            LOGGER.info("Fontes já tentadas hoje ficam para amanhã: {}", skipped);
        }

        try {
            List<CollectionRunResponse> runs = existingOnly
                    ? coordinator.refreshExistingExcept(skipped)
                    : coordinator.collectAllExcept(skipped);

            lastRoundOn.set(today);
            failedInLastRound.clear();

            if (runs != null) {
                runs.forEach(run -> remember(run, today));
            }
        } catch (RuntimeException exception) {
            LOGGER.error("Não foi possível iniciar a coleta agendada: {}", exception.getMessage(), exception);
        }
    }

    @Scheduled(
            cron = "${app.collection.retry-cron:0 45 6,12,18 * * *}",
            zone = "${app.collection.zone:America/Sao_Paulo}")
    public void retryFailed() {
        if (!enabled || coordinator.isRunning() || failedInLastRound.isEmpty()) {return;}

        List<String> due = List.copyOf(failedInLastRound);
        failedInLastRound.clear();

        for (String code : due) {
            try {
                LOGGER.info("Nova tentativa de coleta para {}", code);

                if (existingOnly) {
                    coordinator.refreshExisting(code);
                } else {
                    coordinator.collectSelected(code);
                }
            } catch (RuntimeException exception) {
                LOGGER.error(
                    "Nova tentativa de coleta para {} não iniciou: {}",
                    code,
                    exception.getMessage(),
                    exception);
            }
        }
    }

    @Scheduled(
            cron = "${app.collection.full-cron:0 0 3 * * SUN}",
            zone = "${app.collection.zone:America/Sao_Paulo}")
    public void importNewProducts() {
        if (!enabled || coordinator.isRunning()) {return;}

        LocalDate today = today();

        try {
            List<CollectionRunResponse> runs = coordinator.collectAllExcept(skippedOn(today));

            if (runs != null) {
                runs.forEach(run -> remember(run, today));
            }
        } catch (RuntimeException exception) {
            LOGGER.error("Não foi possível iniciar a importação semanal: {}", exception.getMessage(), exception);
        }
    }

    private void remember(CollectionRunResponse run, LocalDate today) {
        if (run.status() != CollectionStatus.FAILED) {
            refusedOn.remove(run.collectorCode());

            if (ShortCatalog.isReportedIn(run)) {failedInLastRound.add(run.collectorCode());}

            return;
        }

        if (accessRefused(run)) {
            refusedOn.put(run.collectorCode(), today);
            return;
        }

        failedInLastRound.add(run.collectorCode());
    }

    private static boolean accessRefused(CollectionRunResponse run) {
        return run.errorMessage() != null && ACCESS_REFUSED.matcher(run.errorMessage()).find();
    }

    private Set<String> skippedOn(LocalDate day) {
        Set<String> skipped = new HashSet<>();

        refusedOn.forEach((code, refusedDay) -> {
            if (refusedDay.equals(day)) {skipped.add(code);}
        });

        if (day.equals(lastRoundOn.get())) {skipped.addAll(coordinator.collectedOnceADay());}

        return Set.copyOf(skipped);
    }

    private LocalDate today() {
        return clock.instant().atZone(zone).toLocalDate();
    }
}
