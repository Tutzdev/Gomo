package br.com.supermercados.prices.subscription;

import java.time.Instant;

public record SubscriptionStatusResponse(
        boolean premium,
        PremiumSource premiumSource,
        Instant paidUntil,
        boolean renews,
        boolean checkoutAvailable,
        boolean checkoutRenews,
        FreeLimits freeLimits,
        Usage usage) {

    public record FreeLimits(
            int shoppingLists,
            int listItems,
            int activeAlerts,
            int visibleStores) {

        static FreeLimits current() {
            return new FreeLimits(
                FreePlan.MAX_SHOPPING_LISTS,
                FreePlan.MAX_LIST_ITEMS,
                FreePlan.MAX_ACTIVE_ALERTS,
                FreePlan.VISIBLE_STORES);
        }
    }

    public record Usage(long shoppingLists, long activeAlerts) {}
}
