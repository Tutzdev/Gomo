package br.com.supermercados.prices.collection;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CollectionPause {

    private final Set<String> collectorCodes;
    private final LocalDate until;
    private final Clock clock;
    private final ZoneId zone;

    public CollectionPause(
        @Value("${app.collection.paused:}") String collectorCodes,
        @Value("${app.collection.paused-until:}") String until,
        Clock clock,
        @Value("${app.collection.zone:America/Sao_Paulo}") String zone) {

        this.collectorCodes = Arrays.stream(collectorCodes.split(","))
                .map(String::strip)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toUnmodifiableSet());

        if (!this.collectorCodes.isEmpty() && until.isBlank()) {
            throw new IllegalArgumentException("app.collection.paused exige a data de volta em app.collection.paused-until");
        }

        this.until = until.isBlank() ? LocalDate.MIN : LocalDate.parse(until.strip());
        this.clock = clock;
        this.zone = ZoneId.of(zone);
    }

    static CollectionPause none() {
        return new CollectionPause(
            "",
            "",
            Clock.systemUTC(),
            "UTC");
    }

    public boolean covers(String collectorCode) {
        return collectorCodes.contains(collectorCode) && today().isBefore(until);
    }

    public LocalDate until() {
        return until;
    }

    private LocalDate today() {
        return clock.instant().atZone(zone).toLocalDate();
    }
}
