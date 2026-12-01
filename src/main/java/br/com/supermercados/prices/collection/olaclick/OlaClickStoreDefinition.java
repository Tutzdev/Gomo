package br.com.supermercados.prices.collection.olaclick;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.Set;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record OlaClickStoreDefinition(
        String code,
        String chain,
        String name,
        URI website,
        String slug,
        String publishedAddress,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        Set<String> excludedCategories,
        ServedCity city) {

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            code + "_catalog",
            "Loja online " + chain,
            website.toString(),
            Instant.parse("2026-12-01T00:00:00Z"),
            chain,
            "olaclick:" + slug + ":chain",
            "olaclick:" + slug,
            city.id());
    }

    CollectedStore store() {
        return new CollectedStore(
            name,
            address + " - " + city.label(),
            latitude,
            longitude,
            true);
    }
}
