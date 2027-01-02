package br.com.supermercados.prices.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class CollectionPauseTest {

    @Test
    void coversOnlyTheListedSourcesUntilTheReturnDate() {
        CollectionPause pause = pauseAt("2027-01-09T02:59:59Z");

        assertThat(pause.covers("royal_retiro")).isTrue();
        assertThat(pause.covers("spani_resende")).isTrue();
        assertThat(pause.covers("nagumo_volta_redonda")).isFalse();
    }

    @Test
    void endsByItselfOnTheReturnDateInBrazil() {
        assertThat(pauseAt("2027-01-09T03:00:00Z").covers("royal_retiro")).isFalse();
    }

    @Test
    void nothingIsPausedWithoutConfiguration() {
        assertThat(CollectionPause.none().covers("royal_retiro")).isFalse();
    }

    @Test
    void aPauseNeedsAReturnDate() {
        assertThatThrownBy(() -> pause("royal_retiro", "", "2027-01-02T12:00:00Z"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static CollectionPause pauseAt(String now) {
        return pause("royal_retiro, spani_resende", "2027-01-09", now);
    }

    private static CollectionPause pause(
        String codes,
        String until,
        String now) {

        return new CollectionPause(
            codes,
            until,
            Clock.fixed(Instant.parse(now), ZoneOffset.UTC),
            "America/Sao_Paulo");
    }
}
