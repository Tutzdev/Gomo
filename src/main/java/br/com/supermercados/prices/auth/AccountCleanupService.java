package br.com.supermercados.prices.auth;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AccountCleanupService {

    private static final Logger log = LoggerFactory.getLogger(AccountCleanupService.class);
    private static final Duration MINIMUM_RETENTION = Duration.ofDays(1);

    static final int ACCOUNTS_PER_RUN = 500;

    private static final String ABANDONED_ACCOUNTS = "SELECT u.id FROM app_users u WHERE "
            + AccountDeletionService.ABANDONED_ACCOUNT
            + " ORDER BY u.created_at LIMIT ?";

    private final JdbcTemplate jdbc;
    private final AccountDeletionService deletion;
    private final Clock clock;
    private final Duration unverifiedAccountRetention;

    public AccountCleanupService(
        JdbcTemplate jdbc,
        AccountDeletionService deletion,
        Clock clock,
        @Value("${app.cleanup.unverified-account-retention:P30D}") Duration unverifiedAccountRetention) {

        if (unverifiedAccountRetention.compareTo(MINIMUM_RETENTION) < 0) {
            throw new IllegalArgumentException("app.cleanup retention must be at least one day");
        }

        this.jdbc = jdbc;
        this.deletion = deletion;
        this.clock = clock;
        this.unverifiedAccountRetention = unverifiedAccountRetention;
    }

    @Scheduled(cron = "${app.cleanup.cron:0 30 4 * * *}", zone = "${app.collection.zone:America/Sao_Paulo}")
    public void scheduledCleanUp() {
        try {
            Result result = cleanUp();

            log.info(
                "Account cleanup: {} sessions, {} account tokens, {} unverified accounts removed",
                result.sessions(),
                result.accountTokens(),
                result.unverifiedAccounts());
        } catch (RuntimeException exception) {
            log.error("Account cleanup failed", exception);
        }
    }

    public Result cleanUp() {
        Instant now = clock.instant();

        return new Result(
            deleteExpiredSessions(now),
            deleteExpiredAccountTokens(now),
            deleteAbandonedAccounts(now));
    }

    private int deleteExpiredSessions(Instant now) {
        return jdbc.update("DELETE FROM auth_tokens WHERE expires_at <= ?", Timestamp.from(now));
    }

    private int deleteExpiredAccountTokens(Instant now) {
        Timestamp nowTimestamp = Timestamp.from(now);

        return jdbc.update("DELETE FROM email_verification_tokens WHERE expires_at <= ?", nowTimestamp)
                + jdbc.update("DELETE FROM password_reset_tokens WHERE expires_at <= ?", nowTimestamp);
    }

    private int deleteAbandonedAccounts(Instant now) {
        Instant inactiveSince = now.minus(unverifiedAccountRetention);
        Timestamp inactiveSinceTimestamp = Timestamp.from(inactiveSince);

        List<UUID> candidates = jdbc.queryForList(
            ABANDONED_ACCOUNTS,
            UUID.class,
            inactiveSinceTimestamp,
            inactiveSinceTimestamp,
            ACCOUNTS_PER_RUN);

        int deleted = 0;

        for (UUID userId : candidates) {
            if (deletion.deleteAbandonedAccount(userId, inactiveSince)) {deleted++;}
        }

        return deleted;
    }

    public record Result(
            int sessions,
            int accountTokens,
            int unverifiedAccounts) {}
}
