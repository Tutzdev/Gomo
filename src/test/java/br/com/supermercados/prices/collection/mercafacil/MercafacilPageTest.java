package br.com.supermercados.prices.collection.mercafacil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class MercafacilPageTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final MercafacilStoreDefinition store = MercafacilConfiguration.PAME;

    @Test
    void storesEachMarketInItsOwnCity() {
        assertThat(MercafacilConfiguration.PAME.metadata().cityId()).isEqualTo(ServedCity.VOLTA_REDONDA.id());
        assertThat(MercafacilConfiguration.ESTRELA.metadata().cityId()).isEqualTo(ServedCity.QUATIS.id());
        assertThat(MercafacilConfiguration.PRINCESA.metadata().cityId()).isEqualTo(ServedCity.RIO_DE_JANEIRO.id());

        assertThat(MercafacilConfiguration.ESTRELA.metadata().storeSourceReference()).isEqualTo("mercafacil:1");

        assertThat(MercafacilConfiguration.ESTRELA.metadata().sourceBaseUrl())
                .isEqualTo("https://www.estrelaquatis.com.br/loja");
    }

    @Test
    void readsTheDepartmentsOfAChainThatPublishesThemAsAShowcase() throws Exception {
        MercafacilPage page = page("princesa-copacabana-categories");

        assertThat(page.departments())
                .extracting(department -> department.path("slug").asString())
                .containsExactly("promocoes", "carnes-e-pescados", "hortifruti");

        assertThat(page.objects("Store")).singleElement().satisfies(identity -> {
            assertThat(identity.path("id").asString()).isEqualTo(MercafacilConfiguration.PRINCESA.storeId());
            assertThat(identity.path("cnpj").asString()).isEqualTo(MercafacilConfiguration.PRINCESA.cnpj());
            assertThat(identity.path("slug").asString()).isEqualTo(MercafacilConfiguration.PRINCESA.slug());
        });
    }

    @Test
    void findsTheRecordGluedToTheEndOfALengthDelimitedText() {
        String html = """
                <script>self.__next_f.push([1,"23:Td,<p>Ação</p>11:{\\"__typename\\":\\"Store\\",\\"id\\":\\"7\\"}\\n"])</script>
                """;

        assertThat(new MercafacilPage(html, mapper).objects("Store")).singleElement()
                .satisfies(store -> assertThat(store.path("id").asString()).isEqualTo("7"));
    }

    @Test
    void readsActualPublicProductsPaginationAndStoreIdentity() throws Exception {
        MercafacilPage page = page("pame-department");
        assertThat(page.objects("EcommerceProduct")).hasSize(30);
        assertThat(page.pagination().path("records").asInt()).isEqualTo(96);
        assertThat(page.objects("Store")).singleElement().satisfies(identity ->
                assertThat(identity.path("cnpj").asString()).isEqualTo(store.cnpj()));
        var product = new MercafacilProductParser().parse(page.objects("EcommerceProduct").getFirst(), page, store);
        assertThat(product.name()).endsWith("(preço de 1 kg)");
        assertThat(product.regularPrice()).isEqualByComparingTo("25.99");
        assertThat(product.gtin()).isNull();
        assertThat(product.availability()).isEqualTo(StockAvailability.AVAILABLE);
        assertThat(product.imageUrl()).startsWith("https://");
        assertThat(product.originUrl()).endsWith("/produto/m/toucinho-barriga-kg-4178");
    }

    @Test
    void retainsRealPackagingAndDoesNotInventPromotionValidity() throws Exception {
        MercafacilPage page = page("ville-products");
        var product = new MercafacilProductParser().parse(page.objects("EcommerceProduct").get(1), page, store);
        assertThat(product.name()).endsWith("200ml");
        assertThat(product.brand()).isEqualTo("Poliflor");
        assertThat(product.promotionalPrice()).isEqualByComparingTo("8.98");
        assertThat(product.promotionValidUntil()).isNull();
        assertThat(new MercafacilProductParser().parse(page.objects("EcommerceProduct").getFirst(), page, store)
                .imageUrl()).isNull();
    }

    @Test
    void refusesInvalidPagePriceAndUnidentifiedVariants() throws Exception {
        assertThatThrownBy(() -> new MercafacilPage("<html>Indisponível</html>", mapper))
                .hasMessageContaining("reconhecido");
        MercafacilPage page = page("pame-department");
        ObjectNode product = (ObjectNode) page.objects("EcommerceProduct").getFirst().deepCopy();
        product.put("price", 0);
        assertThatThrownBy(() -> new MercafacilProductParser().parse(product, page, store))
                .hasMessageContaining("positivo");
        product.put("price", 10);
        product.putArray("variants").addObject().put("name", "sabores variados");
        assertThatThrownBy(() -> new MercafacilProductParser().parse(product, page, store))
                .hasMessageContaining("individual");
    }

    @Test
    void refusesTheProductTheStoreItselfMarkedAsInactive() throws Exception {
        MercafacilPage page = page("pame-department");
        ObjectNode product = (ObjectNode) page.objects("EcommerceProduct").getFirst().deepCopy();
        product.put("name", "Lagarto Plano Bovino Pedaço kg <<< INATIVO >>>");

        assertThatThrownBy(() -> new MercafacilProductParser().parse(product, page, store))
                .hasMessageContaining("fora de venda");
    }

    private MercafacilPage page(String name) throws Exception {
        try (var input = getClass().getResourceAsStream("/collectors/regional/" + name + ".html")) {
            return new MercafacilPage(new String(input.readAllBytes(), StandardCharsets.UTF_8), mapper);
        }
    }
}
