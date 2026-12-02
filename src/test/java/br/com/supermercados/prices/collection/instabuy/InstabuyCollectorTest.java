package br.com.supermercados.prices.collection.instabuy;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.ObjectMapper;

class InstabuyCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-02T20:00:00Z");

    private final ObjectMapper mapper = new ObjectMapper();
    private final List<String> requested = new ArrayList<>();
    private final Map<String, String> pages = new HashMap<>();

    @Test
    void eachStoreBelongsToItsCity() {
        assertThat(InstabuyConfiguration.SUPERMERCADOS_365.metadata().cityId()).isEqualTo(ServedCity.BARRA_MANSA.id());
        assertThat(InstabuyConfiguration.VENTURAO_VALENCA.metadata().cityId()).isEqualTo(ServedCity.VALENCA.id());

        assertThat(InstabuyConfiguration.VENTURAO_BARRA_DO_PIRAI.metadata().cityId())
                .isEqualTo(ServedCity.BARRA_DO_PIRAI.id());
    }

    @Test
    void theSavedPagesIdentifyEachStoreByItsCnpj() {
        assertThat(new InstabuyPage(fixture("365"), mapper).identity())
                .isEqualTo(new InstabuyPage.Identity("10.645.179/0005-11", "Av. Presidente Kennedy, 3360", "Barra Mansa"));

        assertThat(new InstabuyPage(fixture("venturao-valenca"), mapper).identity().cnpj())
                .isEqualTo(InstabuyConfiguration.VENTURAO_VALENCA.cnpj());

        assertThat(new InstabuyPage(fixture("venturao-bp"), mapper).identity().cnpj())
                .isEqualTo(InstabuyConfiguration.VENTURAO_BARRA_DO_PIRAI.cnpj());
    }

    @Test
    void refusesAPageFromAnotherUnit() {
        pages.put("/", fixture("venturao-valenca"));

        assertThatThrownBy(() -> collector(InstabuyConfiguration.SUPERMERCADOS_365, NOW).collect(this::fetch))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("identidade");
    }

    @Test
    void theHomePageListsDepartmentsAndProducts() {
        InstabuyPage home = new InstabuyPage(fixture("365"), mapper);

        assertThat(home.departmentPaths()).contains("/cat/mercearia", "/cat/alimentos-basicos", "/cat/higiene-e-perfumaria");
        assertThat(home.products()).hasSizeGreaterThan(50);
    }

    @Test
    void readsPricePromotionStockAndLinksOfAPackagedProduct() {
        CollectedProduct biscuit = product(collectHome(NOW), "Biscoito Maizena Piraquê Pacote 175g");

        assertThat(biscuit.regularPrice()).isEqualByComparingTo("3.69");
        assertThat(biscuit.promotionalPrice()).isEqualByComparingTo("2.99");
        assertThat(biscuit.promotionValidUntil()).isEqualTo(Instant.parse("2026-12-07T02:59:59Z"));
        assertThat(biscuit.brand()).isEqualTo("Piraquê");
        assertThat(biscuit.availability()).isEqualTo(StockAvailability.AVAILABLE);
        assertThat(biscuit.sourceReference()).startsWith("instabuy:365supermercados:product:");
        assertThat(biscuit.imageUrl()).startsWith("https://assets.ibecom.com.br/ib.item.image.medium/m-");
        assertThat(biscuit.originUrl()).isEqualTo("https://365supermercados.com.br/p/Biscoito-Maizena-Piraque-Pacote-175g");
    }

    @Test
    void productsSoldByWeightKeepThePriceOfOneKilogram() {
        CollectedProduct chicken = product(collectHome(NOW), "Coxa de Frango Granel (preço de 1 kg)");

        assertThat(chicken.regularPrice()).isEqualByComparingTo("11.98");
        assertThat(chicken.promotionalPrice()).isEqualByComparingTo("9.49");
    }

    @Test
    void anExpiredPromotionIsNotPublished() {
        CollectedProduct biscuit = product(
            collectHome(Instant.parse("2026-12-08T12:00:00Z")),
            "Biscoito Maizena Piraquê Pacote 175g");

        assertThat(biscuit.regularPrice()).isEqualByComparingTo("3.69");
        assertThat(biscuit.promotionalPrice()).isNull();
        assertThat(biscuit.promotionValidUntil()).isNull();
    }

    @Test
    void walksDepartmentsSubcategoriesAndPagesUntilAPageRepeats() {
        pages.put("/", page(List.of(product("h1", "Item da vitrine")), List.of("/cat/mercearia")));
        pages.put("/cat/mercearia", page(List.of(product("a1", "Arroz Tio João 5kg")), List.of("/sub/mercearia/graos")));
        pages.put("/cat/mercearia?page=2", pages.get("/cat/mercearia"));
        pages.put("/sub/mercearia/graos", page(List.of(product("b1", "Feijão Carioca 1kg")), List.of()));
        pages.put("/sub/mercearia/graos?page=2", page(List.of(product("b2", "Feijão Preto 1kg")), List.of()));
        pages.put("/sub/mercearia/graos?page=3", pages.get("/sub/mercearia/graos?page=2"));

        CollectedCatalog catalog = collector(InstabuyConfiguration.SUPERMERCADOS_365, NOW).collect(this::fetch);

        assertThat(catalog.products()).extracting(CollectedProduct::name)
                .containsExactly("Arroz Tio João 5kg", "Feijão Carioca 1kg", "Feijão Preto 1kg", "Item da vitrine");

        assertThat(product(catalog, "Feijão Preto 1kg").category()).isEqualTo("Graos");
        assertThat(product(catalog, "Item da vitrine").category()).isEqualTo("Destaques");

        assertThat(requested).containsExactly(
            "/",
            "/cat/mercearia",
            "/cat/mercearia?page=2",
            "/sub/mercearia/graos",
            "/sub/mercearia/graos?page=2",
            "/sub/mercearia/graos?page=3");
    }

    @Test
    void neverRequestsThePathsTheStoreClosesToRobots() {
        collectHome(NOW);

        assertThat(requested).noneMatch(path -> path.startsWith("/next_api/")
                || path.startsWith("/pesquisar")
                || path.startsWith("/listas/"));
    }

    @Test
    void aBrokenCategoryOnlyLeavesAWarning() {
        pages.put("/", page(List.of(product("h1", "Item da vitrine")), List.of("/cat/quebrada")));
        pages.put("/cat/quebrada", "<html>fora do ar</html>");

        CollectedCatalog catalog = collector(InstabuyConfiguration.SUPERMERCADOS_365, NOW).collect(this::fetch);

        assertThat(catalog.products()).hasSize(1);
        assertThat(catalog.warnings()).anyMatch(warning -> warning.startsWith("Categoria Quebrada incompleta"));
    }

    @Test
    void instabuyStoresAreCollectedOnceADay() {
        assertThat(collector(InstabuyConfiguration.VENTURAO_VALENCA, NOW).collectedOnceADay()).isTrue();
    }

    private CollectedCatalog collectHome(Instant now) {
        pages.put("/", fixture("365"));

        return collector(InstabuyConfiguration.SUPERMERCADOS_365, now).collect(this::fetch);
    }

    private InstabuyCollector collector(InstabuyStoreDefinition store, Instant now) {
        return new InstabuyCollector(store, mapper, Clock.fixed(now, ZoneOffset.UTC), Duration.ZERO);
    }

    private String fetch(URI uri) {
        String path = uri.getRawPath() + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
        requested.add(path);

        return pages.getOrDefault(path, page(List.of(), List.of()));
    }

    private static CollectedProduct product(CollectedCatalog catalog, String name) {
        return catalog.products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static Map<String, Object> product(String id, String name) {
        return Map.of(
            "id",
            id,
            "item_type",
            "product",
            "name",
            name,
            "slug",
            id,
            "unit_type",
            "UNI",
            "price_config",
            Map.of("price", 10.5));
    }

    private String page(List<Map<String, Object>> products, List<String> links) {
        String payload = "1:" + mapper.writeValueAsString(Map.of(
            "cnpj",
            "10.645.179/0005-11",
            "address",
            Map.of("street", "Av. Presidente Kennedy", "street_number", "3360", "city", "Barra Mansa"),
            "products",
            products,
            "links",
            links));

        return "<script>self.__next_f.push(" + mapper.writeValueAsString(List.of(1, payload)) + ")</script>";
    }

    private static String fixture(String store) {
        try (InputStream input = InstabuyCollectorTest.class
                .getResourceAsStream("/collectors/regional/instabuy-" + store + "-home.html")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
