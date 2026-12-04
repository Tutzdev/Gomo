package br.com.supermercados.prices.subscription;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.supermercados.prices.user.User;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PremiumAccessTest {

    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

    private final PremiumAccess access = new PremiumAccess();

    @Test
    void newAccountStartsOnTheFreePlan() {
        User user = newUser();

        assertThat(access.sourceOf(user, NOW)).isEqualTo(PremiumSource.NONE);
        assertThat(access.hasPremium(user, NOW)).isFalse();
    }

    @Test
    void subscriberHasPremium() {
        User user = newUser();
        user.activateSubscription(NOW);

        assertThat(access.sourceOf(user, NOW)).isEqualTo(PremiumSource.SUBSCRIPTION);
    }

    @Test
    void paidPeriodGivesPremiumUntilItEnds() {
        User user = newUser();
        user.extendPaidPremium(NOW.plus(Duration.ofDays(30)), NOW);

        assertThat(access.hasPremium(user, NOW)).isTrue();
        assertThat(access.hasPremium(user, NOW.plus(Duration.ofDays(31)))).isFalse();
    }

    @Test
    void adminHasPremium() {
        User user = newUser();
        user.promoteToAdmin(NOW);

        assertThat(access.sourceOf(user, NOW)).isEqualTo(PremiumSource.ADMIN);
    }

    private static User newUser() {
        return new User("Conta", "conta@example.test", "not-used-by-test", NOW.minus(Duration.ofDays(1)));
    }
}
