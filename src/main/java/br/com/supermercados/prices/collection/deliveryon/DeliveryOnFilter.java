package br.com.supermercados.prices.collection.deliveryon;

import java.util.Set;

record DeliveryOnFilter(
        Set<String> excludedCategories,
        Set<String> excludedKeyPrefixes,
        boolean requiresUnit) {

    static final DeliveryOnFilter NONE = new DeliveryOnFilter(
        Set.of(),
        Set.of(),
        false);

    boolean excludesProduct(String key) {
        return excludedKeyPrefixes.stream().anyMatch(key::startsWith);
    }
}
