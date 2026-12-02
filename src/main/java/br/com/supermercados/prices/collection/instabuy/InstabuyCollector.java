package br.com.supermercados.prices.collection.instabuy;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class InstabuyCollector implements SupermarketCollector {

    static final int MAX_PAGES = 30;
    private static final String HIGHLIGHTS = "Destaques";

    private final InstabuyStoreDefinition store;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Duration delay;

    @Override
    public CollectorMetadata metadata() {
        return store.metadata();
    }

    @Override
    public boolean collectedOnceADay() {
        return true;
    }

    @Override
    public CollectedCatalog collect() {
        return collect(new PublicCatalogHttp(delay)::get);
    }

    CollectedCatalog collect(Function<URI, String> fetch) {
        Instant collectedAt = clock.instant();
        InstabuyPage home = page(fetch, "/");

        if (!store.cnpj().equals(home.identity().cnpj())) {
            throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
        }

        Map<String, Listed> listed = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        Set<String> subcategories = new LinkedHashSet<>();

        for (String department : home.departmentPaths()) {
            subcategories.addAll(readListing(fetch, department, listed, warnings));
        }

        for (String subcategory : subcategories) {
            readListing(fetch, subcategory, listed, warnings);
        }

        home.products().forEach(product -> listed.putIfAbsent(id(product), new Listed(product, HIGHLIGHTS)));

        return catalog(listed, warnings, collectedAt);
    }

    private Set<String> readListing(
        Function<URI, String> fetch,
        String path,
        Map<String, Listed> listed,
        List<String> warnings) {

        Set<String> subcategories = new LinkedHashSet<>();
        Set<String> seenInListing = new LinkedHashSet<>();
        String category = category(path);

        try {
            for (int number = 1; number <= MAX_PAGES; number++) {
                InstabuyPage page = page(fetch, number == 1 ? path : path + "?page=" + number);
                subcategories.addAll(page.subcategoryPaths());

                int before = seenInListing.size();

                for (JsonNode product : page.products()) {
                    seenInListing.add(id(product));
                    listed.putIfAbsent(id(product), new Listed(product, category));
                }

                if (seenInListing.size() == before) {break;}
            }
        } catch (RuntimeException exception) {
            warnings.add("Categoria " + category + " incompleta: " + exception.getMessage());
        }

        return subcategories;
    }

    private CollectedCatalog catalog(Map<String, Listed> listed, List<String> warnings, Instant collectedAt) {
        InstabuyProductParser parser = new InstabuyProductParser(store, collectedAt);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        int skipped = 0;

        for (Listed item : listed.values()) {
            try {
                CollectedProduct product = parser.parse(item.product(), item.category());
                products.putIfAbsent(product.sourceReference(), product);
            } catch (IllegalArgumentException exception) {
                skipped++;
                warnings.add("Produto " + item.product().path("name").asString("?") + ": " + exception.getMessage());
            }
        }

        if (products.isEmpty()) {throw new IllegalStateException("Catálogo sem produtos válidos");}

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            products.size() + skipped,
            collectedAt,
            warnings);
    }

    private InstabuyPage page(Function<URI, String> fetch, String path) {
        return new InstabuyPage(fetch.apply(store.website().resolve(path)), mapper);
    }

    private static String id(JsonNode product) {
        return product.path("id").asString("");
    }

    private static String category(String path) {
        String slug = path.substring(path.lastIndexOf('/') + 1).replace('-', ' ');

        return slug.isEmpty() ? HIGHLIGHTS : Character.toUpperCase(slug.charAt(0)) + slug.substring(1);
    }

    private record Listed(JsonNode product, String category) {}
}
