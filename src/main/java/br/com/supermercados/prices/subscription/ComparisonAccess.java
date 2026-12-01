package br.com.supermercados.prices.subscription;

import br.com.supermercados.prices.auth.AuthenticatedUser;
import java.util.List;

public record ComparisonAccess(
        boolean premium,
        Integer visibleStoreLimit,
        int lockedStores) {

    public static ComparisonAccess premiumAccess() {
        return new ComparisonAccess(true, null, 0);
    }

    public static ComparisonAccess freeAccess() {
        return new ComparisonAccess(false, FreePlan.VISIBLE_STORES, 0);
    }

    public static ComparisonAccess forPlan(boolean premium) {
        return premium ? premiumAccess() : freeAccess();
    }

    public static ComparisonAccess of(AuthenticatedUser user) {
        return forPlan(AuthenticatedUser.hasPremium(user));
    }

    public <T> List<T> visibleOf(List<T> rankedStores) {
        if (visibleStoreLimit == null || rankedStores.size() <= visibleStoreLimit) {return rankedStores;}

        return rankedStores.subList(0, visibleStoreLimit);
    }

    public ComparisonAccess withLockedStores(int lockedStores) {
        return new ComparisonAccess(premium, visibleStoreLimit, lockedStores);
    }
}
