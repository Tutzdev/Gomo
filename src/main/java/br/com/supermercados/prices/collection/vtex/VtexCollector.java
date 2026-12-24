package br.com.supermercados.prices.collection.vtex;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class VtexCollector implements SupermarketCollector {

    static final int PAGE_SIZE = 100;

    private static final Logger LOGGER = LoggerFactory.getLogger(VtexCollector.class);
    private static final int MAXIMUM_PAGES = 50;

    private final VtexStoreDefinition store;
    private final ObjectMapper mapper;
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
        requireStore(read(fetch, "/api/checkout/pub/pickup-points?countryCode=BRA&page=1&pageSize=50&postalCode="
                + store.postalCodeDigits()));

        String regionId = regionId(read(fetch, "/api/checkout/pub/regions?country=BRA&sc=1&postalCode="
                + store.postalCodeDigits()));

        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        int found = 0;

        for (String department : store.departments()) {
            try {
                int received = readDepartment(fetch, regionId, department, products, warnings);
                found += received;
                LOGGER.info("{}: {} concluída, {} registros", store.name(), department, received);
            } catch (IllegalStateException exception) {
                warnings.add("Categoria " + department + " incompleta: " + exception.getMessage());
            }
        }

        if (products.isEmpty()) {
            throw new IllegalStateException("Catálogo sem produtos válidos"
                    + (warnings.isEmpty() ? "" : ": " + warnings.getFirst()));
        }

        return new CollectedCatalog(
            store.store(),
            List.copyOf(products.values()),
            found,
            collectedAt,
            warnings);
    }

    private void requireStore(JsonNode pickupPoints) {
        for (JsonNode entry : pickupPoints.path("items")) {
            JsonNode point = entry.path("pickupPoint");
            JsonNode address = point.path("address");

            if (store.pickupPoint().equals(point.path("id").asString())
                    && point.path("isActive").asBoolean()
                    && store.city().name().equals(address.path("city").asString())
                    && store.city().stateCode().equals(address.path("state").asString())
                    && store.postalCode().equals(address.path("postalCode").asString())
                    && store.streetNumber().equals(address.path("number").asString())) {
                return;
            }
        }

        throw new IllegalStateException("A identidade da unidade mudou: " + store.code());
    }

    private String regionId(JsonNode regions) {
        for (JsonNode region : regions) {
            JsonNode sellers = region.path("sellers");

            if (sellers.size() == 1 && store.seller().equals(sellers.path(0).path("id").asString())) {
                return region.path("id").asString();
            }
        }

        throw new IllegalStateException("A região do CEP não identifica só a unidade " + store.name());
    }

    private int readDepartment(
        Function<URI, String> fetch,
        String regionId,
        String department,
        Map<String, CollectedProduct> products,
        List<String> warnings) {

        VtexProductParser parser = new VtexProductParser(store);
        int received = 0;
        int total = 1;

        for (int page = 1; (page - 1) * PAGE_SIZE < total; page++) {
            if (page > MAXIMUM_PAGES) {throw new IllegalStateException("mais páginas do que a busca pública entrega");}

            JsonNode result = read(fetch, "/api/io/_v/api/intelligent-search/product_search/category-1/" + department
                    + "/region-id/" + regionId + "?count=" + PAGE_SIZE + "&page=" + page
                    + "&locale=pt-BR&hideUnavailableItems=true&sort=name:asc");

            JsonNode listed = result.path("products");
            total = result.path("recordsFiltered").asInt(-1);

            if (total < 0 || listed.size() != Math.clamp(total - (page - 1L) * PAGE_SIZE, 0, PAGE_SIZE)) {
                throw new IllegalStateException("página " + page + " não traz os produtos anunciados");
            }

            received += listed.size();
            listed.forEach(product -> readItems(parser, product, products, warnings));
        }

        return received;
    }

    private static void readItems(
        VtexProductParser parser,
        JsonNode product,
        Map<String, CollectedProduct> products,
        List<String> warnings) {

        for (JsonNode item : product.path("items")) {
            try {
                CollectedProduct collected = parser.parse(product, item);
                products.putIfAbsent(collected.sourceReference(), collected);
            } catch (IllegalArgumentException exception) {
                warnings.add("Produto " + item.path("itemId").asString() + ": " + exception.getMessage());
            }
        }
    }

    private JsonNode read(Function<URI, String> fetch, String path) {
        return mapper.readTree(fetch.apply(store.website().resolve(path)));
    }
}
