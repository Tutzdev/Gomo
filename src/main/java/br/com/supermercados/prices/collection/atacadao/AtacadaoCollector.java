package br.com.supermercados.prices.collection.atacadao;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.supermercados.prices.collection.CatalogCheckpoint;
import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SupermarketCollector;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class AtacadaoCollector implements SupermarketCollector {

    private static final Logger LOGGER = LoggerFactory.getLogger(AtacadaoCollector.class);
    private static final URI WEBSITE = URI.create("https://www.atacadao.com.br");

    private final AtacadaoStoreDefinition definition;
    private final ObjectMapper mapper;
    private final Clock clock;

    @Override
    public CollectorMetadata metadata() {
        return definition.metadata();
    }

    @Override
    public CollectedCatalog collect() {
        PublicCatalogHttp http = new PublicCatalogHttp(Duration.ofSeconds(1));

        JsonNode stores = mapper.readTree(http.get(URI.create(
            "https://bff-frontend-api.cloud.carrefour.com.br/api/v1/store-info?accountName="
                    + definition.seller() + "&type=loja")));

        if (!stores.isArray() || stores.size() != 1) {
            throw new IllegalStateException("Unidade Atacadão não confirmada");
        }

        requireStore(stores.path(0));

        JsonNode regions = mapper.readTree(http.get(WEBSITE.resolve(
            "/api/checkout/pub/regions?postalCode=" + definition.postalCodeDigits() + "&sc=1&country=BRA")));

        String regionId = null;

        for (JsonNode region : regions) {
            for (JsonNode seller : region.path("sellers")) {
                if (definition.seller().equals(seller.path("id").asString())) {regionId = region.path("id").asString();}
            }
        }

        var document = Jsoup.parse(http.get(WEBSITE.resolve("/limpeza")));
        var script = document.selectFirst("script#__NEXT_DATA__");

        if (script == null) {throw new IllegalStateException("Menu público Atacadão indisponível");}

        JsonNode menu = mapper.readTree(script.data()).path("props").path("pageProps")
                .path("cmsMenuCategory").path("menu").path("menuCategories").path("menuItems");

        if (!menu.isArray() || menu.isEmpty()) {throw new IllegalStateException("Departamentos Atacadão ausentes");}

        if (regionId == null) {
            LOGGER.info("{}: região do CEP sem o vendedor; consulta pelo vendedor", definition.name());
        }

        CatalogCheckpoint checkpoint = new CatalogCheckpoint(metadata().code(), clock, mapper);

        AtacadaoCategoryReader categories = new AtacadaoCategoryReader(
            definition,
            new AtacadaoPageReader(http, mapper, WEBSITE),
            checkpoint,
            regionFacets(regionId));

        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        boolean complete = true;
        int found = 0;

        for (JsonNode category : menu) {
            String path = category.path("href").asString().strip();

            if (!definition.collects(AtacadaoCategoryReader.path(category))) {continue;}

            try {
                var result = checkpoint.category(
                    "complete-pages-v4:" + path,
                    CatalogCheckpoint.Category.class,
                    () -> categories.read(category));

                result.products().forEach(product -> products.putIfAbsent(product.sourceReference(), product));
                warnings.addAll(result.warnings());
                found += result.found();
                LOGGER.info("{}: {} concluída, {} registros", definition.name(), path, result.found());
            } catch (RuntimeException exception) {
                complete = false;
                warnings.add("Categoria Atacadão " + path + " incompleta: " + exception.getMessage());
                LOGGER.warn("{}: {}: {}", definition.name(), path, exception.getMessage());
            }
        }

        if (products.isEmpty()) {throw new IllegalStateException("Nenhuma oferta Atacadão utilizável");}

        if (complete) {checkpoint.complete();}

        return new CollectedCatalog(
            definition.store(),
            List.copyOf(products.values()),
            found,
            checkpoint.startedAt(),
            warnings);
    }

    void requireStore(JsonNode store) {
        if (!definition.seller().equals(store.path("accountName").asString())
                || !definition.city().name().equals(store.path("city").asString())
                || !definition.city().stateCode().equals(store.path("uf").asString())
                || !definition.postalCode().equals(store.path("postalCode").asString())
                || !definition.slug().equals(store.path("slug").asString())) {
            throw new IllegalStateException("Identidade da filial Atacadão divergente");
        }
    }

    private List<Map<String, String>> regionFacets(String regionId) {
        Map<String, String> channel = new LinkedHashMap<>();
        channel.put("salesChannel", "1");
        channel.put("seller", definition.seller());

        if (regionId != null) {channel.put("regionId", regionId);}

        List<Map<String, String>> facets = new ArrayList<>();

        if (regionId != null) {facets.add(Map.of("key", "region-id", "value", regionId));}

        facets.add(Map.of("key", "channel", "value", mapper.writeValueAsString(channel)));
        facets.add(Map.of("key", "locale", "value", "pt-BR"));

        return List.copyOf(facets);
    }
}
