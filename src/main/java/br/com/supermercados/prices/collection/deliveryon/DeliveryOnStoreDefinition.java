package br.com.supermercados.prices.collection.deliveryon;

import java.net.URI;
import java.time.Instant;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record DeliveryOnStoreDefinition(
        String code,
        String chain,
        String name,
        String slug,
        String publishedAddress,
        String address,
        DeliveryOnFilter filter,
        ServedCity city) {

    private static final URI PLATFORM = URI.create("https://web.deliveryon.com.br/cardapio/");

    URI website() {
        return PLATFORM.resolve(slug);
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
            "deliveryon:" + slug + ":chain",
            "deliveryon:" + slug,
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
