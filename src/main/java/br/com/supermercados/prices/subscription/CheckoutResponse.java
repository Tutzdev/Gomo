package br.com.supermercados.prices.subscription;

import java.net.URI;

public record CheckoutResponse(String checkoutId, URI checkoutUrl) {}
