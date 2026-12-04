package br.com.supermercados.prices.subscription;

import br.com.supermercados.prices.user.User;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class PremiumAccess {

    public PremiumSource sourceOf(User user, Instant now) {
        return user.premiumSource(now);
    }

    public boolean hasPremium(User user, Instant now) {
        return sourceOf(user, now) != PremiumSource.NONE;
    }
}
