package br.com.supermercados.prices.collection.sistemajj;

import java.net.URI;
import java.time.Instant;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record SistemaJjStoreDefinition(
        String code,
        String chain,
        String name,
        URI website,
        String slug,
        String publishedStreet,
        String publishedPostalCode,
        String address,
        ServedCity city) {

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            code + "_catalog",
            "Loja online " + chain,
            website.toString(),
            Instant.parse("2026-12-24T00:00:00Z"),
            chain,
            "sistemajj:" + slug + ":chain",
            "sistemajj:" + slug,
            city.id());
    }

    CollectedStore store() {
        return new CollectedStore(
            name,
            address + " - " + city.label(),
            null,
            null,
            true);
    }

    URI feed() {
        return website.resolve("/feeds/google-products.xml");
    }

    URI product(String id) {
        return website.resolve("/api/public/v1/products/" + id);
    }
}
