package br.com.supermercados.prices.collection.atacadao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class AtacadaoCollectorTest {

    private static final String RESENDE_STORE = """
            {"accountName":"atacadaobr207","storeName":"Resende","type":"loja","slug":"resende",
             "street":"Av. Francisco Fortes Filho, 5","neighborhood":"Jardim Aliança","city":"Resende","uf":"RJ",
             "postalCode":"27525-598","latitude":-22.47413244557053,"longitude":-44.50783239636526}
            """;

    private static final String BENFICA_STORE = """
            {"accountName":"atacadaobr249","storeName":"Loja - Benfica","type":"loja","slug":"benfica",
             "street":"Avenida Brasil, 3702","neighborhood":"Manguinhos","city":"Rio de Janeiro","uf":"RJ",
             "postalCode":"20930-040","latitude":-22.88012767020989,"longitude":-43.23904053021533}
            """;

    private static final String DUQUE_DE_CAXIAS_STORE = """
            {"accountName":"atacadaobr174","storeName":"Loja - Duque de Caxias","type":"loja","slug":"duque-de-caxias",
             "street":"Rodovia Washington Luiz, 12139","neighborhood":"Vila Actura","city":"Duque de Caxias","uf":"RJ",
             "postalCode":"25230-005","latitude":-22.6975,"longitude":-43.29034}
            """;

    private static final String MARIA_DA_LUZ_STORE = """
            {"accountName":"atacadaobr67","storeName":"Nova Iguaçu Maria da Luz","type":"loja",
             "slug":"nova-iguacu-maria-luz","street":"Rua Alan Kardec, 464","neighborhood":"Maria da Luz",
             "city":"Nova Iguaçu","uf":"RJ","postalCode":"26220-110",
             "latitude":-22.75756012685768,"longitude":-43.43141050508768}
            """;

    private static final String COMENDADOR_SOARES_STORE = """
            {"accountName":"atacadaobr291","storeName":"Loja - Nova Iguaçu Comendador Soares","type":"loja",
             "slug":"nova-iguacu-comendador-soares","street":"Rod. Presidente Dutra, Km 185",
             "neighborhood":"Comendador Soares","city":"Nova Iguaçu","uf":"RJ","postalCode":"26030-003",
             "latitude":-22.7369918,"longitude":-43.4801664}
            """;

    private static final String SAO_GONCALO_STORE = """
            {"accountName":"atacadaobr681","storeName":"Loja - Manilha","type":"loja","slug":"manilha",
             "street":"Rua Oliveira Botelho, 349","neighborhood":"São Gonçalo","city":"RIO DE JANEIRO","uf":"RJ",
             "postalCode":"24425-005","latitude":-22.85264227106165,"longitude":-43.10065268075509}
            """;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void saoGeraldoKeepsTheIdentityThatOwnsItsPriceHistory() {
        CollectorMetadata metadata = AtacadaoStoreDefinition.SAO_GERALDO.metadata();

        assertThat(metadata.code()).isEqualTo("atacadao_sao_geraldo_online");
        assertThat(metadata.sourceCode()).isEqualTo("atacadao_online");
        assertThat(metadata.chainSourceReference()).isEqualTo("atacadao:chain");
        assertThat(metadata.storeSourceReference()).isEqualTo("atacadao:store:815");
        assertThat(metadata.storeDirectorySourceCode()).isEqualTo("atacadao_reviewed_flyers");
        assertThat(metadata.cityId()).isEqualTo(ServedCity.VOLTA_REDONDA.id());
        assertThat(AtacadaoStoreDefinition.SAO_GERALDO.seller()).isEqualTo("atacadaobr815");
    }

    @Test
    void resendeSharesTheSourceAndTheChainButHasItsOwnStore() {
        CollectorMetadata resende = AtacadaoStoreDefinition.RESENDE.metadata();
        CollectorMetadata saoGeraldo = AtacadaoStoreDefinition.SAO_GERALDO.metadata();

        assertThat(resende.sourceCode()).isEqualTo(saoGeraldo.sourceCode());
        assertThat(resende.chainSourceReference()).isEqualTo(saoGeraldo.chainSourceReference());
        assertThat(resende.code()).isNotEqualTo(saoGeraldo.code());
        assertThat(resende.storeSourceReference()).isEqualTo("atacadao:store:207");
        assertThat(resende.cityId()).isEqualTo(ServedCity.RESENDE.id());
    }

    @Test
    void benficaBelongsToRioDeJaneiroAndLeavesElectronicsAndClothingOut() {
        AtacadaoStoreDefinition benfica = AtacadaoStoreDefinition.BENFICA;

        assertThat(benfica.metadata().cityId()).isEqualTo(ServedCity.RIO_DE_JANEIRO.id());
        assertThat(benfica.metadata().storeSourceReference()).isEqualTo("atacadao:store:249");
        assertThat(benfica.collects("/mercearia")).isTrue();
        assertThat(benfica.collects("/eletronicos-e-eletroportateis")).isFalse();
        assertThat(benfica.collects("/vestuario")).isFalse();
        assertThat(AtacadaoStoreDefinition.RESENDE.collects("/vestuario")).isTrue();
    }

    @Test
    void acceptsTheStoreOnlyWhenTheSiteConfirmsTheSameBranch() {
        AtacadaoCollector resende = new AtacadaoCollector(AtacadaoStoreDefinition.RESENDE, mapper, Clock.systemUTC());
        AtacadaoCollector saoGeraldo = new AtacadaoCollector(AtacadaoStoreDefinition.SAO_GERALDO, mapper, Clock.systemUTC());
        JsonNode store = mapper.readTree(RESENDE_STORE);

        assertThatCode(() -> resende.requireStore(store)).doesNotThrowAnyException();
        assertThatThrownBy(() -> saoGeraldo.requireStore(store)).hasMessageContaining("divergente");
        assertThatThrownBy(() -> resende.requireStore(mapper.readTree(RESENDE_STORE.replace("27525-598", "27253-005"))))
                .hasMessageContaining("divergente");
    }

    @Test
    void readsResendePricesFromARealPageWithoutNamingAnotherStore() throws IOException {
        List<CollectedProduct> products = new ArrayList<>();

        for (JsonNode edge : resendePage().path("data").path("search").path("products").path("edges")) {
            products.add(new AtacadaoProductParser().parse(
                edge.path("node"),
                AtacadaoStoreDefinition.RESENDE.seller()));
        }

        assertThat(products).hasSize(5).allSatisfy(product -> assertThat(product.description()).isNull());

        assertThat(products).filteredOn(product -> product.name().equals("Refrigerante Coca-Cola 2L"))
                .singleElement()
                .satisfies(product -> {
                    assertThat(product.regularPrice()).isEqualByComparingTo("11.49");
                    assertThat(product.promotionalPrice()).isEqualByComparingTo("11.09");
                    assertThat(product.promotionCondition()).contains("mínimo 6");
                });
    }

    @Test
    void acceptsBenficaAsTheSitePublishesIt() {
        AtacadaoCollector benfica = new AtacadaoCollector(AtacadaoStoreDefinition.BENFICA, mapper, Clock.systemUTC());

        assertThatCode(() -> benfica.requireStore(mapper.readTree(BENFICA_STORE))).doesNotThrowAnyException();
    }

    @Test
    void acceptsTheBaixadaStoresAsTheSitePublishesThem() {
        AtacadaoCollector caxias = new AtacadaoCollector(
            AtacadaoStoreDefinition.DUQUE_DE_CAXIAS,
            mapper,
            Clock.systemUTC());

        AtacadaoCollector mariaDaLuz = new AtacadaoCollector(
            AtacadaoStoreDefinition.MARIA_DA_LUZ,
            mapper,
            Clock.systemUTC());

        AtacadaoCollector comendadorSoares = new AtacadaoCollector(
            AtacadaoStoreDefinition.COMENDADOR_SOARES,
            mapper,
            Clock.systemUTC());

        assertThatCode(() -> caxias.requireStore(mapper.readTree(DUQUE_DE_CAXIAS_STORE))).doesNotThrowAnyException();
        assertThatCode(() -> mariaDaLuz.requireStore(mapper.readTree(MARIA_DA_LUZ_STORE))).doesNotThrowAnyException();
        assertThatCode(() -> comendadorSoares.requireStore(mapper.readTree(COMENDADOR_SOARES_STORE)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> mariaDaLuz.requireStore(mapper.readTree(COMENDADOR_SOARES_STORE)))
                .hasMessageContaining("divergente");
    }

    @Test
    void acceptsSaoGoncaloWithTheCityTheSitePublishesButKeepsTheRealOne() {
        AtacadaoStoreDefinition saoGoncalo = AtacadaoStoreDefinition.SAO_GONCALO;
        AtacadaoCollector collector = new AtacadaoCollector(saoGoncalo, mapper, Clock.systemUTC());

        assertThatCode(() -> collector.requireStore(mapper.readTree(SAO_GONCALO_STORE))).doesNotThrowAnyException();
        assertThat(saoGoncalo.metadata().cityId()).isEqualTo(ServedCity.SAO_GONCALO.id());
        assertThat(saoGoncalo.store().address()).endsWith("São Gonçalo/RJ");
    }

    @Test
    void everyStoreHasItsOwnCodeAndReference() {
        assertThat(AtacadaoStoreDefinition.STORES).extracting(AtacadaoStoreDefinition::code).doesNotHaveDuplicates();
        assertThat(AtacadaoStoreDefinition.STORES).extracting(AtacadaoStoreDefinition::storeReference)
                .doesNotHaveDuplicates();
    }

    @Test
    void ignoresResendePricesWhenReadingSaoGeraldo() throws IOException {
        JsonNode product = resendePage().path("data").path("search").path("products").path("edges").path(0).path("node");

        assertThatThrownBy(() -> new AtacadaoProductParser().parse(product, AtacadaoStoreDefinition.SAO_GERALDO.seller()))
                .hasMessageContaining("vendedor local");
    }

    private JsonNode resendePage() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/collectors/regional/atacadao-207-bebidas.json")) {
            return mapper.readTree(input);
        }
    }
}
