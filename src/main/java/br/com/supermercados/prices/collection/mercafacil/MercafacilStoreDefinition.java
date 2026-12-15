package br.com.supermercados.prices.collection.mercafacil;

import java.net.URI;
import java.time.Instant;

import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

public record MercafacilStoreDefinition(
        String code,
        String chain,
        String name,
        URI website,
        String slug,
        String storeId,
        String cnpj,
        String address,
        ServedCity city) {

    public CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            code + "_catalog",
            "Catálogo público " + chain,
            website.resolve("/" + slug).toString(),
            Instant.parse("2026-09-18T00:00:00Z"),
            chain,
            "mercafacil:" + code + ":chain",
            "mercafacil:" + storeId,
            city.id());
    }
}
