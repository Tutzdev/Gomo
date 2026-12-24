package br.com.supermercados.prices.collection.deliveryon;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import br.com.supermercados.prices.collection.deliveryon.DeliveryOnPage.Category;
import br.com.supermercados.prices.collection.deliveryon.DeliveryOnPage.Listing;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class DeliveryOnCollector implements SupermarketCollector {

    private final DeliveryOnStoreDefinition store;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        String html = new PublicCatalogHttp(delay).get(store.website());

        return read(new DeliveryOnPage(html, mapper), clock.instant());
    }

    CollectedCatalog read(DeliveryOnPage page, Instant collectedAt) {
        if (!store.publishedAddress().equals(page.publishedAddress())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }

        DeliveryOnProductParser parser = new DeliveryOnProductParser(store);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        Set<String> conflicting = new LinkedHashSet<>();
        List<String> warnings = new ArrayList<>();

        for (Category category : page.categories()) {
            if (store.filter().excludedCategories().contains(category.name())) {continue;}

            for (Listing listing : category.listings()) {
                try {
                    CollectedProduct product = parser.parse(category.name(), listing);
                    CollectedProduct previous = products.putIfAbsent(product.sourceReference(), product);

                    if (previous != null && previous.regularPrice().compareTo(product.regularPrice()) != 0) {
                        conflicting.add(product.sourceReference());
                    }
                } catch (IllegalArgumentException exception) {
                    warnings.add(warning(DeliveryOnProductParser.listedName(listing), exception.getMessage()));
                }
            }
        }

        for (String reference : conflicting) {
            CollectedProduct removed = products.remove(reference);
            warnings.add(warning(removed.name(), "Nome repetido com preços diferentes"));
        }

        if (products.isEmpty()) {throw new IllegalStateException("Catálogo sem produtos válidos");}

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            products.size() + (int) warnings.stream().filter(CollectedCatalog::isSkippedProduct).count(),
            collectedAt,
            warnings);
    }

    private static String warning(String name, String reason) {
        return "Produto " + name + ": " + reason;
    }
}
