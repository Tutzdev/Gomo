package br.com.supermercados.prices.collection.olaclick;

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
import br.com.supermercados.prices.collection.olaclick.OlaClickPage.Category;
import br.com.supermercados.prices.collection.olaclick.OlaClickPage.Product;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class OlaClickCollector implements SupermarketCollector {

    private final OlaClickStoreDefinition store;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        PublicCatalogHttp http = new PublicCatalogHttp(delay);
        OlaClickPage home = new OlaClickPage(http.get(store.website().resolve("/")), mapper);
        Instant collectedAt = clock.instant();
        OlaClickPage catalog = new OlaClickPage(http.get(store.website().resolve("/products")), mapper);

        return read(home, catalog, collectedAt);
    }

    CollectedCatalog read(OlaClickPage home, OlaClickPage catalog, Instant collectedAt) {
        if (!store.publishedAddress().equals(home.publishedAddress())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }

        OlaClickProductParser parser = new OlaClickProductParser(store);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();

        for (Category category : catalog.categories()) {
            if (category.favorite() || store.excludedCategories().contains(category.slug())) {continue;}

            for (Product product : category.products()) {
                var result = parser.parse(category, product);
                result.products().forEach(item -> products.putIfAbsent(item.sourceReference(), item));
                warnings.addAll(result.warnings());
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
}
