package br.com.supermercados.prices.collection.sistemajj;

import java.net.URI;
import java.util.function.Function;

import br.com.supermercados.prices.collection.sistemajj.SistemaJjFeed.Item;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class SistemaJjUnits {

    private final SistemaJjStoreDefinition store;
    private final ObjectMapper mapper;
    private final Function<URI, String> fetch;
    private boolean unavailable;

    boolean weighed(Item item) {
        if (!SistemaJjProductParser.needsPublishedUnit(item)) {return SistemaJjProductParser.pricedByKilogram(item);}

        return "KG".equalsIgnoreCase(published(item));
    }

    private String published(Item item) {
        if (unavailable) {throw new IllegalArgumentException("Unidade de venda não confirmada");}

        String unit = read(item);

        if (unit.isBlank()) {throw new IllegalArgumentException("Unidade de venda não publicada");}

        return unit;
    }

    private String read(Item item) {
        try {
            return mapper.readTree(fetch.apply(store.product(item.id()))).path("unit").asString("");
        } catch (IllegalStateException exception) {
            unavailable = true;
            throw new IllegalArgumentException("Unidade de venda não confirmada", exception);
        }
    }
}
