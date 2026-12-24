package br.com.supermercados.prices.collection.sistemajj;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.ObjectMapper;

class SistemaJjCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-24T21:00:00Z");

    private static final Map<String, String> UNITS = Map.of(
        "3", "KG",
        "67", "KG",
        "170", "UN",
        "5256", "KG",
        "8137", "KG",
        "8580", "UN",
        "9102", "UN");

    private final List<String> requested = new ArrayList<>();

    @Test
    void bonsAmigosIsStoredInPirai() {
        CollectorMetadata metadata = collector(NOW).metadata();

        assertThat(metadata.cityId()).isEqualTo(ServedCity.PIRAI.id());
        assertThat(metadata.storeSourceReference()).isEqualTo("sistemajj:bonsamigos");
    }

    @Test
    void keepsTheStoreAddressAndCountsEveryPublishedItem() {
        CollectedCatalog catalog = read(NOW);

        assertThat(catalog.store().address()).isEqualTo("Rua Barão do Piraí, 504 - Centro - Piraí/RJ");
        assertThat(catalog.collectedAt()).isEqualTo(NOW);
        assertThat(catalog.foundCount()).isEqualTo(15);
        assertThat(catalog.products()).hasSize(13);
    }

    @Test
    void readsPackagedProductsWithTheirBarcode() {
        CollectedProduct pineapple = product(NOW, "4286");

        assertThat(pineapple.name()).isEqualTo("ABACAXI CALDA SCHRAMM 400GR");
        assertThat(pineapple.gtin()).isEqualTo("07896536500168");
        assertThat(pineapple.regularPrice()).isEqualByComparingTo("25.90");
        assertThat(pineapple.promotionalPrice()).isNull();
        assertThat(pineapple.availability()).isEqualTo(StockAvailability.AVAILABLE);
        assertThat(pineapple.originUrl()).isEqualTo("https://bonsamigos.sistemajj.com.br/produto/4286");
    }

    @Test
    void namesThePriceOfOneKilogram() {
        assertThat(product(NOW, "507").name()).isEqualTo("ABACATE (preço de 1 kg)");
        assertThat(product(NOW, "4331").name()).isEqualTo("CROKISSIMO SALSA E CEBOLA (preço de 1 kg)");
        assertThat(product(NOW, "172").name()).isEqualTo("ARROZ PAGLIARIN T1 1KG");
    }

    @Test
    void asksTheStoreForTheUnitOnlyWhenTheNameDoesNotSettleIt() {
        read(NOW);

        assertThat(requested).containsExactlyInAnyOrder(
            "/",
            "/feeds/google-products.xml",
            "/api/public/v1/products/3",
            "/api/public/v1/products/67",
            "/api/public/v1/products/170",
            "/api/public/v1/products/5256",
            "/api/public/v1/products/8137",
            "/api/public/v1/products/8580",
            "/api/public/v1/products/9102");
    }

    @Test
    void neverTakesANumberInTheNameAsTheWeight() {
        assertThat(product(NOW, "3").name()).isEqualTo("ALHO NACIONAL ROXO N° 8 (preço de 1 kg)");
        assertThat(product(NOW, "8137").name()).isEqualTo("SHORT RIB ANGUS 888 (preço de 1 kg)");
        assertThat(product(NOW, "5256").name()).isEqualTo("QUEIJO PARMESAO FRACIONADO ROSENA (preço de 1 kg)");
        assertThat(product(NOW, "67").name()).isEqualTo("LARANJA PERA (preço de 1 kg)");
        assertThat(product(NOW, "170").name()).isEqualTo("ABACAXI");
    }

    @Test
    void readsAThousandWrittenWithASpace() {
        assertThat(product(NOW, "7137").name()).isEqualTo("REMOVEDOR AMALIA 1000ML");
    }

    @Test
    void discardsUnitItemsNamedByTheKilogram() {
        assertThat(read(NOW).warnings()).containsExactlyInAnyOrder(
            "Produto 8580: Nome por kg em item vendido por unidade",
            "Produto 9102: Nome por kg em item vendido por unidade");
    }

    @Test
    void appliesThePromotionOnlyInsideItsPublishedPeriod() {
        CollectedProduct milk = product(NOW, "14");

        assertThat(milk.regularPrice()).isEqualByComparingTo("5.75");
        assertThat(milk.promotionalPrice()).isEqualByComparingTo("4.99");
        assertThat(milk.promotionValidUntil()).isEqualTo("2026-12-25T02:59:59Z");

        CollectedProduct afterwards = product(Instant.parse("2026-12-25T09:00:00Z"), "14");

        assertThat(afterwards.promotionalPrice()).isNull();
        assertThat(afterwards.promotionValidUntil()).isNull();
    }

    @Test
    void stopsAskingForUnitsWhenTheStoreRefuses() {
        CollectedCatalog catalog = collector(NOW).collect(
            uri -> {
                if (uri.getPath().startsWith("/api/")) {
                    requested.add(uri.getPath());
                    throw new IllegalStateException("Fonte respondeu HTTP 429");
                }

                return fixture("bons-amigos-home.html");
            },
            uri -> fixture("bons-amigos-feed.xml"));

        assertThat(requested).hasSize(1);
        assertThat(catalog.products()).hasSize(8);

        assertThat(catalog.warnings())
                .hasSize(7)
                .allMatch(warning -> warning.endsWith("Unidade de venda não confirmada"));
    }

    @Test
    void refusesAnotherAddress() {
        String moved = fixture("bons-amigos-home.html").replace("RUA BARAO DO PIRAI, 504", "RUA NOVA, 1");

        assertThatThrownBy(() -> collector(NOW).collect(uri -> moved, uri -> fixture("bons-amigos-feed.xml")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("bons_amigos_pirai");
    }

    @Test
    void refusesAPageThatIsNotTheCatalog() {
        String home = fixture("bons-amigos-home.html");

        assertThatThrownBy(() -> collector(NOW).collect(uri -> home, uri -> home))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Resposta da loja sem o catálogo de produtos");
    }

    private CollectedProduct product(Instant now, String id) {
        return read(now).products().stream()
                .filter(product -> product.sourceReference().equals("sistemajj:bonsamigos:product:" + id))
                .findFirst()
                .orElseThrow();
    }

    private CollectedCatalog read(Instant now) {
        return collector(now).collect(this::page, this::page);
    }

    private String page(URI uri) {
        String path = uri.getPath();
        requested.add(path);

        if (path.equals("/")) {return fixture("bons-amigos-home.html");}

        if (path.equals("/feeds/google-products.xml")) {return fixture("bons-amigos-feed.xml");}

        String id = path.substring(path.lastIndexOf('/') + 1);

        return "{\"id\":\"" + id + "\",\"unit\":\"" + UNITS.get(id) + "\"}";
    }

    private static SistemaJjCollector collector(Instant now) {
        return new SistemaJjCollector(
            SistemaJjConfiguration.BONS_AMIGOS,
            new ObjectMapper(),
            Clock.fixed(now, ZoneOffset.UTC),
            Duration.ZERO);
    }

    private static String fixture(String name) {
        try (var stream = SistemaJjCollectorTest.class.getResourceAsStream("/collectors/regional/" + name)) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
