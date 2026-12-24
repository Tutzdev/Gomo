package br.com.supermercados.prices.collection.sistemajj;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import br.com.supermercados.prices.collection.sistemajj.SistemaJjFeed.Item;
import br.com.supermercados.prices.collection.sistemajj.SistemaJjPage.Address;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class SistemaJjCollector implements SupermarketCollector {

    private static final Duration FEED_TIMEOUT = Duration.ofSeconds(90);
    private static final Map<String, String> XML = Map.of("Accept", "application/xml");

    private final SistemaJjStoreDefinition store;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        PublicCatalogHttp http = new PublicCatalogHttp(delay, FEED_TIMEOUT);

        return collect(http::get, uri -> http.request(uri, XML, null));
    }

    CollectedCatalog collect(Function<URI, String> fetch, Function<URI, String> fetchXml) {
        requireStore(new SistemaJjPage(fetch.apply(store.website().resolve("/")), mapper).publishedAddress());

        Instant collectedAt = clock.instant();
        SistemaJjFeed feed = new SistemaJjFeed(fetchXml.apply(store.feed()));
        SistemaJjProductParser parser = new SistemaJjProductParser(store, collectedAt);
        SistemaJjUnits units = new SistemaJjUnits(store, mapper, fetch);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        List<Item> items = feed.items();

        for (Item item : items) {
            try {
                CollectedProduct product = parser.parse(item, units.weighed(item));
                products.putIfAbsent(product.sourceReference(), product);
            } catch (IllegalArgumentException exception) {
                warnings.add("Produto " + item.id() + ": " + exception.getMessage());
            }
        }

        if (products.isEmpty()) {throw new IllegalStateException("Catálogo sem produtos válidos");}

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            items.size(),
            collectedAt,
            warnings);
    }

    private void requireStore(Address address) {
        if (!store.publishedStreet().equals(address.street())
                || !store.publishedPostalCode().equals(address.postalCode())
                || !store.city().name().equalsIgnoreCase(address.city())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }
    }
}
