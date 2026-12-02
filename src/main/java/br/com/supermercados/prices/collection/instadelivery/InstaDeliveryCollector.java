package br.com.supermercados.prices.collection.instadelivery;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import br.com.supermercados.prices.collection.instadelivery.InstaDeliveryCatalog.Group;
import br.com.supermercados.prices.collection.instadelivery.InstaDeliveryCatalog.Item;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class InstaDeliveryCollector implements SupermarketCollector {

    private final InstaDeliveryStoreDefinition store;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        Instant collectedAt = clock.instant();
        String json = new PublicCatalogHttp(delay).get(store.catalog());

        return read(new InstaDeliveryCatalog(json, mapper), collectedAt);
    }

    CollectedCatalog read(InstaDeliveryCatalog catalog, Instant collectedAt) {
        if (!store.publishedAddress().equals(catalog.publishedAddress())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }

        InstaDeliveryProductParser parser = new InstaDeliveryProductParser(store);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();

        for (Group group : catalog.groups()) {
            if (!group.visible() || store.excludedGroups().contains(group.name())) {continue;}

            for (Item item : group.items()) {
                read(parser, group, item, products, warnings);
            }
        }

        if (products.isEmpty()) {throw new IllegalStateException("Catálogo sem produtos válidos");}

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            products.size() + warnings.size(),
            collectedAt,
            warnings);
    }

    private static void read(
        InstaDeliveryProductParser parser,
        Group group,
        Item item,
        Map<String, CollectedProduct> products,
        List<String> warnings) {

        try {
            CollectedProduct collected = parser.parse(group, item);
            products.putIfAbsent(collected.sourceReference(), collected);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            warnings.add("Produto " + item.name() + ": " + exception.getMessage());
        }
    }
}
