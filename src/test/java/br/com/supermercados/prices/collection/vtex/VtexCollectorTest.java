package br.com.supermercados.prices.collection.vtex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.json.JsonMapper;

class VtexCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-24T04:40:00Z");

    private static final String PICKUP_POINTS = """
            {"items":[{"pickupPoint":{"id":"prezunicb731_B731","isActive":true,"address":{
             "postalCode":"22280-003","city":"Rio de Janeiro","state":"RJ","number":"260"}}}]}
            """;

    private static final String REGIONS = """
            [{"id":"v2.D399","sellers":[{"id":"prezunicb731"}]}]
            """;

    private static final String NO_PRODUCTS = """
            {"recordsFiltered":0,"products":[]}
            """;

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final List<URI> requested = new ArrayList<>();

    @Test
    void readsTheRegionalPricesOfTheConfirmedStore() {
        CollectedCatalog catalog = collector().collect(site(PICKUP_POINTS, REGIONS, fixture("prezunic-731-carnes")));

        assertThat(catalog.warnings()).isEmpty();
        assertThat(catalog.foundCount()).isEqualTo(2);
        assertThat(catalog.collectedAt()).isEqualTo(NOW);
        assertThat(catalog.store().address()).isEqualTo("Rua General Polidoro, 260 - Botafogo - Rio de Janeiro/RJ");

        assertThat(catalog.products()).extracting(CollectedProduct::name).containsExactly(
            "Acém Bovino em Cubos (preço de 1 kg)",
            "Bacon Fatiado Aurora 250g");

        assertThat(requested).filteredOn(uri -> uri.getPath().contains("product_search"))
                .allSatisfy(uri -> assertThat(uri.getPath()).endsWith("/region-id/v2.D399"));
    }

    @Test
    void keepsTheKilogramPriceAndTheBarcodeOnlyWhereTheyIdentifyTheProduct() {
        List<CollectedProduct> products = collector()
                .collect(site(PICKUP_POINTS, REGIONS, fixture("prezunic-731-carnes")))
                .products();

        assertThat(products.getFirst()).satisfies(meat -> {
            assertThat(meat.regularPrice()).isEqualByComparingTo("49.99");
            assertThat(meat.gtin()).isNull();
            assertThat(meat.category()).isEqualTo("Carnes e Aves");
        });

        assertThat(products.getLast()).satisfies(bacon -> {
            assertThat(bacon.regularPrice()).isEqualByComparingTo("21.99");
            assertThat(bacon.promotionalPrice()).isNull();
            assertThat(bacon.validUntil()).isNull();
            assertThat(bacon.gtin()).isEqualTo("07891164003050");
            assertThat(bacon.availability()).isEqualTo(StockAvailability.AVAILABLE);
            assertThat(bacon.imageUrl()).startsWith("https://");
            assertThat(bacon.originUrl()).startsWith("https://www.prezunic.com.br/").endsWith("/p");
        });
    }

    @Test
    void readsThePromotionWithoutInventingItsValidity() {
        var products = mapper.readTree(fixture("sams-6277-acougue")).path("products");
        VtexProductParser parser = new VtexProductParser(VtexConfiguration.SAMS_CLUB);
        CollectedProduct bacon = parser.parse(products.path(0), products.path(0).path("items").path(0));
        CollectedProduct sirloin = parser.parse(products.path(1), products.path(1).path("items").path(0));

        assertThat(bacon.regularPrice()).isEqualByComparingTo("22.90");
        assertThat(bacon.promotionalPrice()).isEqualByComparingTo("18.98");
        assertThat(bacon.promotionValidUntil()).isNull();
        assertThat(sirloin.promotionalPrice()).isEqualByComparingTo("69.98");
        assertThat(sirloin.gtin()).isNull();
    }

    @Test
    void refusesAnotherStoreOrARegionServedByMoreThanOneStore() {
        String products = fixture("prezunic-731-carnes");

        String twoSellers = """
                [{"id":"v2.OTHER","sellers":[{"id":"prezunicb731"},{"id":"prezunicb708"}]}]
                """;

        assertThatThrownBy(() -> collector().collect(site(PICKUP_POINTS.replace("260", "261"), REGIONS, products)))
                .hasMessageContaining("identidade da unidade mudou");

        assertThatThrownBy(() -> collector().collect(site(PICKUP_POINTS, twoSellers, products)))
                .hasMessageContaining("não identifica só a unidade");
    }

    @Test
    void discardsTheDepartmentWhosePageIsShort() {
        String shortPage = fixture("prezunic-731-carnes").replace("\"recordsFiltered\": 2", "\"recordsFiltered\": 3");

        assertThatThrownBy(() -> collector().collect(site(PICKUP_POINTS, REGIONS, shortPage)))
                .hasMessageContaining("Catálogo sem produtos válidos")
                .hasMessageContaining("produtos anunciados");
    }

    @Test
    void skipsOnlyTheProductWithoutAUsablePrice() {
        String withoutPrice = fixture("prezunic-731-carnes").replace("\"Price\": 21.99", "\"Price\": 0");
        CollectedCatalog catalog = collector().collect(site(PICKUP_POINTS, REGIONS, withoutPrice));

        assertThat(catalog.products()).singleElement()
                .satisfies(product -> assertThat(product.name()).startsWith("Acém"));

        assertThat(catalog.warnings()).singleElement()
                .satisfies(warning -> assertThat(CollectedCatalog.isSkippedProduct(warning)).isTrue());
    }

    @Test
    void placesBothChainsInRioDeJaneiro() {
        assertThat(VtexConfiguration.PREZUNIC.metadata().cityId()).isEqualTo(ServedCity.RIO_DE_JANEIRO.id());
        assertThat(VtexConfiguration.PREZUNIC.metadata().storeSourceReference()).isEqualTo("prezunic:store:prezunicb731");
        assertThat(VtexConfiguration.SAMS_CLUB.metadata().cityId()).isEqualTo(ServedCity.RIO_DE_JANEIRO.id());
    }

    @Test
    void caxiasSharesTheChainWithBotafogoButHasItsOwnStore() {
        CollectorMetadata caxias = VtexConfiguration.PREZUNIC_CAXIAS.metadata();
        CollectorMetadata botafogo = VtexConfiguration.PREZUNIC.metadata();

        assertThat(caxias.cityId()).isEqualTo(ServedCity.DUQUE_DE_CAXIAS.id());
        assertThat(caxias.storeSourceReference()).isEqualTo("prezunic:store:prezunicb713");
        assertThat(caxias.code()).isNotEqualTo(botafogo.code());
        assertThat(caxias.sourceCode()).isEqualTo(botafogo.sourceCode());
        assertThat(caxias.chainSourceReference()).isEqualTo(botafogo.chainSourceReference());
    }

    @Test
    void fonsecaBelongsToNiteroi() {
        CollectorMetadata fonseca = VtexConfiguration.PREZUNIC_FONSECA.metadata();

        assertThat(fonseca.cityId()).isEqualTo(ServedCity.NITEROI.id());
        assertThat(fonseca.storeSourceReference()).isEqualTo("prezunic:store:prezunicb722");
        assertThat(fonseca.chainSourceReference()).isEqualTo(VtexConfiguration.PREZUNIC.metadata().chainSourceReference());
    }

    @Test
    void caxiasDoesNotAcceptTheBotafogoStore() {
        VtexCollector caxias = new VtexCollector(
            VtexConfiguration.PREZUNIC_CAXIAS,
            mapper,
            Clock.fixed(NOW, ZoneOffset.UTC),
            Duration.ZERO);

        assertThatThrownBy(() -> caxias.collect(site(PICKUP_POINTS, REGIONS, fixture("prezunic-731-carnes"))))
                .hasMessageContaining("identidade da unidade mudou");
    }

    private VtexCollector collector() {
        return new VtexCollector(
            VtexConfiguration.PREZUNIC,
            mapper,
            Clock.fixed(NOW, ZoneOffset.UTC),
            Duration.ZERO);
    }

    private Function<URI, String> site(String pickupPoints, String regions, String meatDepartment) {
        return uri -> {
            requested.add(uri);

            if (uri.getPath().endsWith("/pickup-points")) {return pickupPoints;}

            if (uri.getPath().endsWith("/regions")) {return regions;}

            return uri.getPath().contains("/category-1/carnes-e-aves/") ? meatDepartment : NO_PRODUCTS;
        };
    }

    private static String fixture(String name) {
        try (InputStream input = VtexCollectorTest.class.getResourceAsStream("/collectors/regional/" + name + ".json")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
