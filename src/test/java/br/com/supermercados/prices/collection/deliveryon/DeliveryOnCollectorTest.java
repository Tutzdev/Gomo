package br.com.supermercados.prices.collection.deliveryon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.ObjectMapper;

class DeliveryOnCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-02T18:00:00Z");

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void storesEachMarketInItsOwnCity() {
        assertThat(collector(DeliveryOnConfiguration.VITORIA).metadata().cityId())
                .isEqualTo(ServedCity.BARRA_DO_PIRAI.id());

        assertThat(collector(DeliveryOnConfiguration.BEIRA_RIO).metadata().cityId())
                .isEqualTo(ServedCity.BARRA_DO_PIRAI.id());

        assertThat(collector(DeliveryOnConfiguration.MERCADINHO).metadata().cityId())
                .isEqualTo(ServedCity.VALENCA.id());

        assertThat(collector(DeliveryOnConfiguration.JOIA_DO_NILO).metadata().cityId())
                .isEqualTo(ServedCity.VALENCA.id());

        assertThat(collector(DeliveryOnConfiguration.JULINHO).metadata().storeSourceReference())
                .isEqualTo("deliveryon:mercearialevemais");

        assertThat(DeliveryOnConfiguration.VITORIA.website())
                .hasToString("https://web.deliveryon.com.br/cardapio/vitoria");
    }

    @Test
    void keepsTheStoreAddressAndCountsEveryListing() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.JULINHO, "julinho");

        assertThat(catalog.store().name()).isEqualTo("Hortifruti do Julinho Leve Mais Barroso");
        assertThat(catalog.store().address()).isEqualTo("Rua do Barroso, 150 - Barroso - Valença/RJ");
        assertThat(catalog.collectedAt()).isEqualTo(NOW);
        assertThat(catalog.foundCount()).isEqualTo(31);
        assertThat(catalog.foundCount()).isEqualTo(catalog.products().size() + catalog.warnings().size());
    }

    @Test
    void readsAKilogramWordWithoutNumberAsThePriceOfOneKilogram() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.JULINHO, "julinho");

        assertThat(product(catalog, "BANANA PRATA (preço de 1 kg)").regularPrice()).isEqualByComparingTo("7.99");
        assertThat(product(catalog, "MARACUJÁ (preço de 1 kg)").regularPrice()).isEqualByComparingTo("18.99");
        assertThat(product(catalog, "LARANJA LIMA (preço de 1 kg)").regularPrice()).isEqualByComparingTo("6.99");
        assertThat(product(catalog, "FEIJÃO VERMELHO DA ROÇA 1KG").regularPrice()).isEqualByComparingTo("10.00");
        assertThat(product(catalog, "COUVE FLOR (UND)").regularPrice()).isEqualByComparingTo("8.90");
    }

    @Test
    void rejectsApproximateWeights() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.JULINHO, "julinho");

        assertThat(catalog.warnings())
                .hasSize(2)
                .allMatch(warning -> warning.startsWith("Produto UVA"))
                .allMatch(warning -> warning.endsWith("Peso aproximado não confirma a base do preço"))
                .allMatch(CollectedCatalog::isSkippedProduct);
    }

    @Test
    void takesThePackageSizeFromTheDescriptionOnlyWhenItIsTheOnlyOne() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.MERCADINHO, "mercadinho");

        assertThat(product(catalog, "AÇÚCAR CARAVELAS 1kg").regularPrice()).isEqualByComparingTo("8.00");
        assertThat(product(catalog, "NESCAU GRANDE 370g").regularPrice()).isEqualByComparingTo("17.50");
        assertThat(product(catalog, "REQUEIJÃO BOA NOVA 200g").regularPrice()).isEqualByComparingTo("13.00");
        assertThat(product(catalog, "ARROZ TIPO 1 PAGLIARIN 1KG").regularPrice()).isEqualByComparingTo("12.00");
        assertThat(product(catalog, "MIOJO DE CARNE NISSIN").regularPrice()).isEqualByComparingTo("4.50");
        assertThat(product(catalog, "YOPRO BEBIDA LÁCTEA UHT CHOCOLATE").description()).contains("15g");
    }

    @Test
    void publishesTheListedPriceAsAnOnlineOffer() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.VITORIA, "vitoria");
        CollectedProduct ham = product(catalog, "Embutido Pernil Perdigao (preço de 1 kg)");

        assertThat(ham.regularPrice()).isEqualByComparingTo("47.69");
        assertThat(ham.promotionalPrice()).isNull();
        assertThat(ham.category()).isEqualTo("Frios e Laticinios");
        assertThat(ham.availability()).isEqualTo(StockAvailability.UNKNOWN);
        assertThat(ham.sourceReference()).isEqualTo("deliveryon:vitoria:product:embutido-pernil-perdigao-kg");
        assertThat(ham.originUrl()).isEqualTo("https://web.deliveryon.com.br/cardapio/vitoria");
    }

    @Test
    void readsTheButcherCutsAsThePriceOfOneKilogram() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.BEIRA_RIO, "beirario");

        assertThat(catalog.store().address())
                .isEqualTo("Avenida Ramiro Jaime da Fonseca, 32 - Centro - Barra do Piraí/RJ");

        assertThat(catalog.warnings()).isEmpty();
        assertThat(product(catalog, "ALCATRA COM MAMINHA (preço de 1 kg)").regularPrice()).isEqualByComparingTo("65.90");
        assertThat(product(catalog, "PÉ FRESCO CHISPE (preço de 1 kg)").regularPrice()).isEqualByComparingTo("9.99");
        assertThat(product(catalog, "PRESUNTO SEARA (preço de 1 kg)").regularPrice()).isEqualByComparingTo("31.90");
        assertThat(product(catalog, "CARVAO - 5KG").regularPrice()).isEqualByComparingTo("31.90");
        assertThat(product(catalog, "SAL GROSSO - 1KG").regularPrice()).isEqualByComparingTo("3.49");
    }

    @Test
    void keepsOnlyThePackagedGoodsAndPlainBreadOfTheBakery() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.JOIA_DO_NILO, "joia-do-nilo");

        assertThat(catalog.store().address()).isEqualTo("Rua Comendador Araújo Leite, 127 - Centro - Valença/RJ");
        assertThat(catalog.foundCount()).isEqualTo(75);
        assertThat(catalog.products()).hasSize(47);
        assertThat(product(catalog, "ARROZ PAGLIARIN 1KG TIPO 1").regularPrice()).isEqualByComparingTo("6.90");
        assertThat(product(catalog, "PAO FRANCÊS EMB. C/ 5 UN").regularPrice()).isEqualByComparingTo("5.00");
        assertThat(product(catalog, "OVOS CAIPIRA 12 UNIDADES").regularPrice()).isEqualByComparingTo("16.90");

        assertThat(catalog.products())
                .extracting(CollectedProduct::category)
                .doesNotContain("LANCHES MATINAIS", "CONFEITARIA");

        assertThat(catalog.warnings()).contains(
            "Produto MINI FOLHADO PRESUNTO E QUEIJO EMB. C/ 3 UNIDADES: Item de preparo da loja fora da comparação",
            "Produto PÃO DE GOIABADA UNIDADE: Item de preparo da loja fora da comparação",
            "Produto PIZZA DE PORTUGUESA: Item de preparo da loja fora da comparação",
            "Produto SANDUICHE NATURAL DE FRANGO UN: Item de preparo da loja fora da comparação",
            "Produto MONSTER ENERGY ULTRA: Item sem medida nem quantidade",
            "Produto FILTRO DE PAPEL TRES CORAÇÕES 103: Item sem medida nem quantidade");
    }

    @Test
    void neverTurnsAnApproximateWeightFromTheDescriptionIntoThePackageSize() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.JOIA_DO_NILO, "joia-do-nilo");

        assertThat(catalog.warnings()).contains(
            "Produto QUEIJO MINAS FRESCAL DA ROÇA UNIDADE: Peso aproximado não confirma a base do preço",
            "Produto QUEIJO 4 QUEIJOS REINO CANASTRA: Peso aproximado não confirma a base do preço",
            "Produto BISCOITO DE POLVILHO UNIDADE: Peso aproximado não confirma a base do preço");

        assertThat(product(catalog, "PAO DE FORMA TRADICIONAL UNIDADE").regularPrice()).isEqualByComparingTo("8.00");
    }

    @Test
    void dropsARepeatedNameWithTwoPricesAndKeepsOneOfTheSamePrice() {
        CollectedCatalog catalog = read(DeliveryOnConfiguration.VITORIA, "vitoria");

        assertThat(catalog.products()).extracting(CollectedProduct::name).doesNotContain("Toddy Pote 370g");
        assertThat(catalog.warnings()).contains("Produto Toddy Pote 370g: Nome repetido com preços diferentes");

        assertThat(catalog.products())
                .filteredOn(product -> product.sourceReference().endsWith(":bolo-de-fuba-400g"))
                .hasSize(1);
    }

    @Test
    void refusesAPageFromAnotherAddress() {
        String moved = fixture("vitoria").replace("Rua Aureliano Garcia, 244", "Rua Dr. Mário Ramos, 10");
        DeliveryOnCollector collector = collector(DeliveryOnConfiguration.VITORIA);

        assertThatThrownBy(() -> collector.read(new DeliveryOnPage(moved, mapper), NOW))
                .hasMessageContaining("identidade da unidade mudou");
    }

    @Test
    void refusesAPageWithoutThePublicMenu() {
        String empty = fixture("julinho").replaceAll("(?s)<section aria-label=\"Cardápio\">.*</section>", "");
        DeliveryOnCollector collector = collector(DeliveryOnConfiguration.JULINHO);

        assertThatThrownBy(() -> collector.read(new DeliveryOnPage(empty, mapper), NOW))
                .hasMessageContaining("sem cardápio público");
    }

    @Test
    void neverAcceptsAListingWithoutAPositivePrice() {
        DeliveryOnProductParser parser = new DeliveryOnProductParser(DeliveryOnConfiguration.JULINHO);

        assertThatThrownBy(() -> parser.parse("FRUTAS", new DeliveryOnPage.Listing("LIMÃO - KG — 0.00", "")))
                .hasMessageContaining("não positivo");

        assertThatThrownBy(() -> parser.parse("FRUTAS", new DeliveryOnPage.Listing("LIMÃO - KG", "")))
                .hasMessageContaining("fora do formato");
    }

    private DeliveryOnCollector collector(DeliveryOnStoreDefinition store) {
        return new DeliveryOnCollector(
            store,
            mapper,
            Clock.systemUTC(),
            Duration.ZERO);
    }

    private CollectedCatalog read(DeliveryOnStoreDefinition store, String fixture) {
        return collector(store).read(new DeliveryOnPage(fixture(fixture), mapper), NOW);
    }

    private static CollectedProduct product(CollectedCatalog catalog, String name) {
        return catalog.products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Produto ausente: " + name));
    }

    private String fixture(String name) {
        String path = "/collectors/regional/deliveryon-" + name + ".html";

        try (InputStream input = getClass().getResourceAsStream(path)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
