package br.com.supermercados.prices.collection.instadelivery;

import java.net.URI;
import java.time.Instant;
import java.util.Set;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record InstaDeliveryStoreDefinition(
        String code,
        String chain,
        String name,
        String slug,
        String publishedAddress,
        String address,
        Set<String> excludedGroups,
        ServedCity city) {

    private static final URI STOREFRONT = URI.create("https://instadelivery.com.br/");
    private static final URI API = URI.create("https://app.instadelivery.com.br/api/stores/by-slug/");

    URI website() {
        return STOREFRONT.resolve(slug);
    }

    URI catalog() {
        return API.resolve(slug);
    }

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            code + "_catalog",
            "Loja online " + chain,
            website().toString(),
            Instant.parse("2026-12-02T00:00:00Z"),
            chain,
            "instadelivery:" + slug + ":chain",
            "instadelivery:" + slug,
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
}
