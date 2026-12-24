package br.com.supermercados.prices.collection.olaclick;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.ObjectMapper;

class OlaClickCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-01T16:30:00Z");

    private final ObjectMapper mapper = new ObjectMapper();

    private final OlaClickCollector collector = new OlaClickCollector(
        OlaClickConfiguration.REZENDE,
        mapper,
        Clock.systemUTC(),
        Duration.ZERO);

    @Test
    void rezendeIsStoredInBarraMansa() {
        CollectorMetadata metadata = collector.metadata();

        assertThat(metadata.cityId()).isEqualTo(ServedCity.BARRA_MANSA.id());
        assertThat(metadata.storeSourceReference()).isEqualTo("olaclick:acouguerezende");
    }

    @Test
    void keepsTheStoreAddressAndTheCollectionTime() throws IOException {
        CollectedCatalog catalog = read();

        assertThat(catalog.store().address())
                .isEqualTo("Av. Cristiano dos Reis Meireles Filho, 530 - Vista Alegre - Barra Mansa/RJ");

        assertThat(catalog.collectedAt()).isEqualTo(NOW);
        assertThat(catalog.foundCount()).isEqualTo(catalog.products().size() + catalog.warnings().size());
    }

    @Test
    void usesTheOneKilogramVariantOfWeighedProducts() throws IOException {
        CollectedProduct acem = product("ACÉM (preço de 1 kg)");
        CollectedProduct chickenHeart = product("CORAÇÃO DE GALINHA CONGELADO (preço de 1 kg)");

        assertThat(acem.regularPrice()).isEqualByComparingTo("41.98");
        assertThat(chickenHeart.regularPrice()).isEqualByComparingTo("49.98");
        assertThat(read().products()).extracting(CollectedProduct::name).doesNotContain("ACÉM 500 g");
    }

    @Test
    void neverTakesTheUnitPriceAsTheKilogramPrice() throws IOException {
        CollectedProduct paio = product("LINGUIÇA PAIO (preço de 1 kg)");

        assertThat(paio.regularPrice()).isEqualByComparingTo("26.98");
    }

    @Test
    void keepsTheSoldWeightWhenThereIsNoKilogramVariant() throws IOException {
        assertThat(product("QUEIJO MUSSARELA 100 g").regularPrice()).isEqualByComparingTo("5.39");
        assertThat(product("QUEIJO MUSSARELA 500 g").regularPrice()).isEqualByComparingTo("26.99");
    }

    @Test
    void readsEachPackageAndFlavourAsItsOwnProduct() throws IOException {
        CollectedProduct rice = product("ARROZ 5KG");

        assertThat(rice.regularPrice()).isEqualByComparingTo("26.98");
        assertThat(rice.category()).isEqualTo("ARROZ, FEIJÃO E GRÃOS");
        assertThat(rice.originUrl()).isEqualTo("https://acouguerezende.ola.click/arroz-feijao-e-graos/arroz-5kg");
        assertThat(rice.imageUrl()).startsWith("https://assets.olaclick.app/");
        assertThat(rice.availability()).isEqualTo(StockAvailability.UNKNOWN);

        assertThat(product("FEIJÃO DA ROÇA 1KG PRETO").regularPrice()).isEqualByComparingTo("12.98");
        assertThat(product("FEIJÃO DA ROÇA 1KG VERMELHO").regularPrice()).isEqualByComparingTo("14.98");
        assertThat(product("Margarina Qualy 500g").regularPrice()).isEqualByComparingTo("12.98");
    }

    @Test
    void readsThePriceBeforeThePromotionAsTheRegularPrice() throws IOException {
        CollectedProduct ribs = product("COSTELINHA COM SUAN (preço de 1 kg)");

        assertThat(ribs.regularPrice()).isEqualByComparingTo("18.98");
        assertThat(ribs.promotionalPrice()).isEqualByComparingTo("17.98");
        assertThat(ribs.promotionValidUntil()).isNull();
    }

    @Test
    void rejectsWhatHasNoConfirmedPriceWithTheReason() throws IOException {
        assertThat(read().warnings())
                .anyMatch(warning -> warning.contains("CALABRESA SADIA") && warning.contains("sem base de preço"))
                .anyMatch(warning -> warning.contains("SALAME FRIMESA") && warning.contains("sem base de preço"))
                .anyMatch(warning -> warning.contains("OSSO COM TUTANO") && warning.contains("encomenda"))
                .allMatch(CollectedCatalog::isSkippedProduct);
    }

    @Test
    void rejectsAProductPublishedWithoutAPrice() {
        String data = """
                <script id="__NUXT_DATA__">[[1],{"name":2,"slug":3,"type":4,"products":5},"Bebidas","bebidas","NORMAL",
                [6],{"name":7,"slug":8,"visible":9,"product_variants":10},"Suco","suco",true,[11],
                {"id":12,"price":13},"v1",0]</script>
                """;
        var category = page(data).categories().getFirst();
        var result = new OlaClickProductParser(OlaClickConfiguration.REZENDE).parse(category, category.products().getFirst());

        assertThat(result.products()).isEmpty();
        assertThat(result.warnings()).containsExactly("Produto Suco: Preço não positivo");
    }

    @Test
    void leavesKitsOutAndReadsHighlightedProductsOnlyOnce() throws IOException {
        assertThat(read().products())
                .extracting(CollectedProduct::name)
                .noneMatch(name -> name.startsWith("KIT"))
                .doesNotHaveDuplicates()
                .contains("SALSICHA SADIA (preço de 1 kg)");

        assertThat(product("SALSICHA SADIA (preço de 1 kg)").category()).isEqualTo("LINGUIÇA");
    }

    @Test
    void stopsWhenTheSitePublishesAnotherAddress() throws IOException {
        String moved = fixture("rezende-home.html").replace("Vista Alegre, Barra Mansa", "Centro, Resende");

        assertThatThrownBy(() -> collector.read(page(moved), page(fixture("rezende-products.html")), NOW))
                .hasMessageContaining("identidade da unidade mudou");
    }

    @Test
    void readsTheStoreAtTheUrlItPublishesForItself() throws IOException {
        String website = OlaClickConfiguration.REZENDE.website().toString();

        assertThat(fixture("rezende-home.html"))
                .contains("\"url\":\"" + website + "\"")
                .contains("\"menu\":\"" + website + "/products\"");
    }

    @Test
    void stopsWhenTheDomainExpiresAndOnlyShowsAParkingPage() throws IOException {
        OlaClickPage parked = page(fixture("rezende-parked-domain.html"));

        assertThatThrownBy(() -> collector.read(parked, parked, NOW))
                .hasMessageContaining("sem endereço publicado");
    }

    @Test
    void failsInsteadOfReturningAnEmptyCatalog() {
        assertThatThrownBy(() -> page("<html></html>").categories()).hasMessageContaining("sem catálogo");
        assertThatThrownBy(() -> page("<script id=\"__NUXT_DATA__\">[[]]</script>").categories())
                .hasMessageContaining("sem categorias");
    }

    private CollectedProduct product(String name) throws IOException {
        return read().products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Produto ausente: " + name));
    }

    private CollectedCatalog read() throws IOException {
        return collector.read(
            page(fixture("rezende-home.html")),
            page(fixture("rezende-products.html")),
            NOW);
    }

    private OlaClickPage page(String html) {
        return new OlaClickPage(html, mapper);
    }

    private String fixture(String name) throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/collectors/regional/" + name)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
