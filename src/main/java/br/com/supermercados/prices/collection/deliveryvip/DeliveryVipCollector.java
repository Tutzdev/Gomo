package br.com.supermercados.prices.collection.deliveryvip;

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
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Category;
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Product;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
final class DeliveryVipCollector implements SupermarketCollector {

    private final DeliveryVipStoreDefinition store;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        return collect(new PublicCatalogHttp(delay)::get);
    }

    CollectedCatalog collect(Function<URI, String> fetch) {
        Instant collectedAt = clock.instant();

        if (!page(fetch, "/about").text().contains(store.publishedAddress())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }

        DeliveryVipProductParser parser = new DeliveryVipProductParser(store);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();

        for (Category category : page(fetch, "/catalog/categories").categories()) {
            if (store.excludedCategories().contains(category.name())) {continue;}

            try {
                List<Product> listed = page(fetch, category.productsPath()).products();

                if (listed.isEmpty()) {throw new IllegalStateException("nenhum produto na página");}

                listed.forEach(product -> read(parser, category, product, products, warnings));
            } catch (IllegalStateException exception) {
                warnings.add("Categoria " + category.name() + " incompleta: " + exception.getMessage());
            }
        }

        if (products.isEmpty()) {throw new IllegalStateException("Catálogo sem produtos válidos");}

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            products.size() + (int) warnings.stream().filter(CollectedCatalog::isSkippedProduct).count(),
            collectedAt,
            warnings);
    }

    private static void read(
        DeliveryVipProductParser parser,
        Category category,
        Product product,
        Map<String, CollectedProduct> products,
        List<String> warnings) {

        try {
            CollectedProduct collected = parser.parse(category, product);
            products.putIfAbsent(collected.sourceReference(), collected);
        } catch (IllegalArgumentException exception) {
            warnings.add("Produto " + product.name() + ": " + exception.getMessage());
        }
    }

    private DeliveryVipPage page(Function<URI, String> fetch, String path) {
        return new DeliveryVipPage(fetch.apply(store.website().resolve(path)));
    }
}
