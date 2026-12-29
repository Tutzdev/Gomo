package br.com.supermercados.prices.subscription;

import br.com.supermercados.prices.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscription")
public class SubscriptionController {

    private final SubscriptionService subscriptions;
    private final PaidSubscriptionService paidSubscriptions;

    public SubscriptionController(SubscriptionService subscriptions, PaidSubscriptionService paidSubscriptions) {
        this.subscriptions = subscriptions;
        this.paidSubscriptions = paidSubscriptions;
    }

    @GetMapping
    public SubscriptionStatusResponse status(@AuthenticationPrincipal AuthenticatedUser user) {
        return subscriptions.status(user.id());
    }

    @PostMapping("/checkout")
    public CheckoutResponse startCheckout(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody StartCheckoutRequest request) {

        return paidSubscriptions.startCheckout(user.id(), request.billingCycle());
    }

    @GetMapping("/checkout/{checkoutId}")
    public CheckoutStatusResponse checkoutStatus(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable String checkoutId) {

        return paidSubscriptions.checkoutStatus(user.id(), checkoutId);
    }

    @DeleteMapping
    public SubscriptionStatusResponse cancelSubscription(@AuthenticationPrincipal AuthenticatedUser user) {
        paidSubscriptions.cancel(user.id());

        return subscriptions.status(user.id());
    }

    @GetMapping("/premium-value")
    public PremiumValueResponse premiumValue(
        @AuthenticationPrincipal AuthenticatedUser user,
        @RequestParam UUID cityId) {

        return subscriptions.premiumValue(user.id(), cityId);
    }
}
