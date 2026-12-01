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
                "https://bff-frontend-api.cloud.carrefour.com.br/api/v1/store-info?accountName=" + definition.seller() + "&type=loja")));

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

        List<Map<String, String>> facets;

        if (regionId != null) {
            facets = List.of(
                Map.of("key", "region-id", "value", regionId),
                Map.of("key", "channel", "value", mapper.writeValueAsString(Map.of("salesChannel", "1", "seller", definition.seller(), "regionId", regionId))),
                Map.of("key", "locale", "value", "pt-BR"));
        } else {
            LOGGER.info("{}: região do CEP sem o vendedor; consulta pelo vendedor", definition.name());

            facets = List.of(
                Map.of("key", "channel", "value", mapper.writeValueAsString(Map.of("salesChannel", "1", "seller", definition.seller()))),
                Map.of("key", "locale", "value", "pt-BR"));
        }

        CatalogCheckpoint checkpoint = new CatalogCheckpoint(metadata().code(), clock, mapper);
        Map<String, CollectedProduct> products = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        boolean complete = true;
        int found = 0;

        for (JsonNode category : menu) {
            String path = category.path("href").asString().strip();

            try {
                var result = checkpoint.category("complete-pages-v3:" + path, CatalogCheckpoint.Category.class,
                        () -> collectCategory(http, facets, category, checkpoint));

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

    private CatalogCheckpoint.Category collectCategory(
        PublicCatalogHttp http,
        List<Map<String, String>> region,
        JsonNode category,
        CatalogCheckpoint checkpoint) {

        String path = URI.create(category.path("href").asString().strip()).getPath();

        if (!path.matches("/[a-z0-9/-]+")) {throw new IllegalStateException("Categoria inválida");}

        List<Map<String, String>> facets = new ArrayList<>();
        String[] parts = path.substring(1).split("/");

        for (int index = 0; index < parts.length; index++) {
            facets.add(Map.of("key", "category-" + (index + 1), "value", parts[index]));
        }

        facets.addAll(region);
        List<CollectedProduct> products = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        AtacadaoProductParser parser = new AtacadaoProductParser();
        AtacadaoPageReader reader = new AtacadaoPageReader(http, mapper, WEBSITE);
        int total = -1;
        int received = 0;

        for (int offset = 0; offset < 1000 && (total < 0 || offset < total); offset += 20) {
            int pageOffset = offset;
            AtacadaoPageReader.Page result;

            try {
                result = checkpoint.category(path + ":recovered-page:" + offset, AtacadaoPageReader.Page.class,
                        () -> reader.read(facets, pageOffset, 20));
            } catch (RuntimeException exception) {
                warnings.add("Categoria " + path + " interrompida na posição " + offset + ": " + exception.getMessage());
                break;
            }

            if (offset == 0 && (result.total() > 1000 || !result.warnings().isEmpty())
                    && !category.path("subCategories").isEmpty()) {
                for (JsonNode child : category.path("subCategories")) {
                    try {
                        var subcategory = collectCategory(http, region, child, checkpoint);
                        products.addAll(subcategory.products());
                        warnings.addAll(subcategory.warnings());
                        received += subcategory.found();
                    } catch (RuntimeException exception) {
                        warnings.add("Subcategoria " + child.path("href").asString() + ": " + exception.getMessage());
                    }
                }

                return new CatalogCheckpoint.Category(products, received, warnings);
            }

            if (total >= 0 && result.total() >= 0 && total != result.total()) {
                warnings.add("Total de " + path + " mudou durante a coleta; ofertas já recebidas preservadas.");
                break;
            }

            if (result.total() >= 0) {total = result.total();}

            warnings.addAll(result.warnings().stream().map(warning -> path + ": " + warning).toList());
            received += result.edges().size();

            if (offset % 400 == 0) {LOGGER.info("{}: {} página em {}, total {}", definition.name(), path, offset, total);}

            for (JsonNode edge : result.edges()) {
                try {
                    products.add(parser.parse(edge.path("node"), definition.seller()));
                } catch (RuntimeException exception) {
                    warnings.add("Produto Atacadão " + edge.path("node").path("sku").asString() + ": " + exception.getMessage());
                }
            }
        }

        if (total > 1000) {
            warnings.add("Categoria " + path + " excede as 50 páginas públicas e não tem subdivisão disponível.");
        }

        return new CatalogCheckpoint.Category(products, received, warnings);
    }
}
