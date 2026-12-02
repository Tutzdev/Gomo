package br.com.supermercados.prices.collection.deliveryvip;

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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Category;
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Product;
import br.com.supermercados.prices.price.StockAvailability;

class DeliveryVipCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-01T18:00:00Z");

    private final DeliveryVipCollector collector = new DeliveryVipCollector(
        DeliveryVipConfiguration.PADRAO,
        Clock.fixed(NOW, ZoneOffset.UTC),
        Duration.ZERO);

    private final Map<String, String> pages = new HashMap<>();
    private final List<String> requested = new ArrayList<>();

    @BeforeEach
    void loadSavedPages() {
        pages.put("/about", fixture("about"));
        pages.put("/catalog/categories", fixture("categories"));

        for (Category category : new DeliveryVipPage(fixture("categories")).categories()) {
            if (!category.name().equals("KITS")) {
                pages.put(category.productsPath(), fixture(category.name().toLowerCase()));
            }
        }
    }

    @Test
    void saysItIsAButcherShopInVoltaRedonda() {
        CollectedCatalog catalog = collect();

        assertThat(collector.metadata().cityId()).isEqualTo(ServedCity.VOLTA_REDONDA.id());
        assertThat(catalog.store().name()).isEqualTo("Açougue Padrão Voldac");
        assertThat(catalog.store().address()).isEqualTo("Avenida Nossa Senhora do Amparo, 758 - Voldac - Volta Redonda/RJ");
        assertThat(catalog.collectedAt()).isEqualTo(NOW);
    }

    @Test
    void readsThePublishedPriceAndTheMeasurementInTheName() {
        CollectedProduct charcoal = product("Carvão Vitória 3kg");

        assertThat(charcoal.regularPrice()).isEqualByComparingTo("19.00");
        assertThat(charcoal.promotionalPrice()).isNull();
        assertThat(charcoal.category()).isEqualTo("DIVERSOS");
        assertThat(charcoal.availability()).isEqualTo(StockAvailability.UNKNOWN);
        assertThat(charcoal.sourceReference()).startsWith("deliveryvip:acouguepadrao:product:");
        assertThat(charcoal.originUrl()).startsWith("https://acouguepadrao.dvstore.com.br/catalog/products/");
        assertThat(product("Coca Cola 2L").regularPrice()).isEqualByComparingTo("13.50");
    }

    @Test
    void takesTheMeasurementFromTheDescriptionOnlyWhenItIsExact() {
        assertThat(product("Orégano 100g").regularPrice()).isEqualByComparingTo("3.90");
        assertThat(product("Pernil em Bifes 500g").regularPrice()).isEqualByComparingTo("8.45");
        assertThat(product("Sal de Parrilla – Tradicional – Amafil 500g").regularPrice()).isEqualByComparingTo("14.90");
    }

    @Test
    void rejectsApproximateWeightsEvenWhenMisspelled() {
        assertThat(collect().warnings())
                .anyMatch(warning -> warning.startsWith("Produto Drumet de frango: Peso aproximado"))
                .anyMatch(warning -> warning.startsWith("Produto Sobrecoxa: Peso aproximado"))
                .anyMatch(warning -> warning.startsWith("Produto Carne moída: Peso aproximado"));
    }

    @Test
    void rejectsProductsWithoutAClearMeasurement() {
        assertThat(collect().warnings())
                .contains(
                    "Produto Sal Rosa Moído: Sem peso ou medida clara",
                    "Produto Farofa - Tradicional: Sem peso ou medida clara")
                .allMatch(CollectedCatalog::isSkippedProduct);
    }

    @Test
    void neverPublishesAVariableOrAmbiguousPrice() {
        assertThatThrownBy(() -> parse(List.of("A partir de R$ 22,45"))).hasMessageContaining("Preço variável");
        assertThatThrownBy(() -> parse(List.of("R$ 22,45", "R$ 19,90"))).hasMessageContaining("preço único");
        assertThatThrownBy(() -> parse(List.of())).hasMessageContaining("preço único");
        assertThatThrownBy(() -> parse(List.of("R$ 0,00"))).hasMessageContaining("não positivo");
        assertThat(parse(List.of("R$ 1.234,50")).regularPrice()).isEqualByComparingTo("1234.50");
    }

    @Test
    void doesNotEvenRequestTheKits() {
        CollectedCatalog catalog = collect();

        assertThat(catalog.products()).extracting(CollectedProduct::category).doesNotContain("KITS");
        assertThat(requested).noneMatch(path -> path.contains("b97f167c-cfa2-4770-8295-cd68049ccdd4"));
        assertThat(catalog.foundCount()).isEqualTo(catalog.products().size() + catalog.warnings().size());
    }

    @Test
    void keepsTheOtherCategoriesAndReportsTheOneThatFailed() {
        pages.values().removeIf(html -> html.equals(fixture("suino")));

        assertThat(collect().warnings())
                .anyMatch(warning -> warning.startsWith("Categoria SUINO incompleta"))
                .anyMatch(warning -> !CollectedCatalog.isSkippedProduct(warning));

        assertThat(product("Carvão Vitória 3kg")).isNotNull();
    }

    @Test
    void reportsACategoryThatComesBackEmpty() {
        pages.replaceAll((path, html) -> html.equals(fixture("bebidas")) ? "<html></html>" : html);

        assertThat(collect().warnings()).contains("Categoria BEBIDAS incompleta: nenhum produto na página");
    }

    @Test
    void stopsWhenTheStorePublishesAnotherAddress() {
        pages.put("/about", fixture("about").replace("Voldac", "Retiro"));

        assertThatThrownBy(this::collect).hasMessageContaining("identidade da unidade mudou");
        assertThat(requested).containsExactly("/about");
    }

    private CollectedProduct parse(List<String> prices) {
        Product product = new Product("1", "Carvão 3kg", "", prices, null);

        return new DeliveryVipProductParser(DeliveryVipConfiguration.PADRAO)
                .parse(new Category("DIVERSOS", "/catalog/products"), product);
    }

    private CollectedProduct product(String name) {
        return collect().products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Produto ausente: " + name));
    }

    private CollectedCatalog collect() {
        return collector.collect(this::fetch);
    }

    private String fetch(URI uri) {
        String path = uri.getRawQuery() == null ? uri.getRawPath() : uri.getRawPath() + "?" + uri.getRawQuery();
        requested.add(path);

        if (!pages.containsKey(path)) {throw new IllegalStateException("Fonte respondeu HTTP 500");}

        return pages.get(path);
    }

    private static String fixture(String name) {
        try (InputStream input = DeliveryVipCollectorTest.class
                .getResourceAsStream("/collectors/regional/padrao-" + name + ".html")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
