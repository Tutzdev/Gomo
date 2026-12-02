package br.com.supermercados.prices.collection.instabuy;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record InstabuyStoreDefinition(
        String code,
        String chain,
        String name,
        URI website,
        String slug,
        String cnpj,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        ServedCity city) {

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            code + "_catalog",
            "Loja online " + chain,
            website.toString(),
            Instant.parse("2026-12-02T00:00:00Z"),
            chain,
            "instabuy:" + slug + ":chain",
            "instabuy:" + slug,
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
