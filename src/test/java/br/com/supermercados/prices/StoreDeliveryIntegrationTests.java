package br.com.supermercados.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.price.PriceObservation;
import br.com.supermercados.prices.price.PriceService;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.store.StoreResponse;
import br.com.supermercados.prices.store.StoreService;
import br.com.supermercados.prices.support.PostgresTestDatabase;
import br.com.supermercados.prices.support.SignedInAccounts;
import br.com.supermercados.prices.support.SignedInAccounts.Account;
import jakarta.persistence.EntityManager;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql("/fixtures/catalog.sql")
@TestPropertySource(properties = "app.site-url=https://gomo.example.test")
class StoreDeliveryIntegrationTests {

    private static final UUID PORTO_REAL = UUID.fromString("2cc770d3-b6fd-4f35-85fe-20651d775029");
    private static final UUID ITATIAIA = UUID.fromString("de8bb66a-910d-4baa-8c00-be23f0ab6c5f");
    private static final UUID QUATIS = ServedCity.QUATIS.id();
    private static final UUID RESENDE = ServedCity.RESENDE.id();
    private static final UUID PRODUCT = UUID.fromString("00000000-0000-0000-0000-000000000301");

    private static final String SHELL = """
            <!doctype html>
            <html lang="pt-BR"><head><title>Gomo</title></head><body><div id="root"></div></body></html>
            """;

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PriceService prices;
    @Autowired private StoreService stores;
    @Autowired private EntityManager entityManager;

    private UUID estrelaSource;
    private UUID estrela;
    private UUID atacadao;
    private UUID coffee;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws IOException {
        Path index = Files.createTempFile("gomo-delivery-index", ".html");
        Files.writeString(index, SHELL);
        index.toFile().deleteOnExit();

        PostgresTestDatabase.register(registry);
        registry.add("app.seo.index-file", index::toString);
    }

    @BeforeEach
    void collectedStores() {
        estrelaSource = source("estrela_quatis_catalog");
        estrela = store(estrelaSource, "mercafacil:1", "Estrela Supermercados Centro", QUATIS);

        UUID atacadaoSource = source("atacadao_reviewed_flyers");
        atacadao = store(atacadaoSource, "atacadao:store:207", "Atacadão Resende", RESENDE);

        coffee = catalogItem("Café Fictício 500 g");
        price(estrelaSource, estrela, "10.00", 0);
        price(atacadaoSource, atacadao, "9.00", 0);
    }

    @Test
    void eachCityIsServedByItsOwnStoresAndByTheOneThatDeliversThere() {
        assertThat(storeIds(PORTO_REAL)).containsExactly(estrela);
        assertThat(storeIds(ITATIAIA)).containsExactly(atacadao);
        assertThat(storeIds(QUATIS)).containsExactly(estrela);
        assertThat(storeIds(RESENDE)).containsExactly(atacadao);
        assertThat(storeIds(ServedCity.BARRA_MANSA.id())).isEmpty();
    }

    @Test
    void theStoreStaysInItsCityAndSaysWhereItDelivers() throws Exception {
        mvc.perform(get("/api/v1/stores").param("cityId", PORTO_REAL.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].cityId").value(QUATIS.toString()))
                .andExpect(jsonPath("$.content[0].deliveries[0].cityId").value(PORTO_REAL.toString()))
                .andExpect(jsonPath("$.content[0].deliveries[0].deliveryDays")
                        .value("De segunda a sábado; em Bulhões e Parque Mariana, de terça a sexta"));

        mvc.perform(get("/api/v1/stores/{id}", atacadao))
                .andExpect(jsonPath("$.cityId").value(RESENDE.toString()))
                .andExpect(jsonPath("$.deliveries[0].cityId").value(ITATIAIA.toString()))
                .andExpect(jsonPath("$.deliveries[0].deliveryDays").isEmpty());
    }

    @Test
    void theListOfAllStoresCountsEachStoreOnce() throws Exception {
        mvc.perform(get("/api/v1/stores"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].id", contains(atacadao.toString(), estrela.toString())));
    }

    @Test
    void aClosedStoreStopsServingTheCityWhereItDelivered() {
        jdbc.update("UPDATE stores SET active = FALSE WHERE id = ?", estrela);

        assertThat(storeIds(PORTO_REAL)).isEmpty();
    }

    @Test
    void searchProductPageAndComparisonShowTheDeliveringStoreOnlyInItsCities() throws Exception {
        mvc.perform(get("/api/v1/catalog/items").param("query", "cafe").param("cityId", PORTO_REAL.toString()))
                .andExpect(jsonPath("$.content[0].pricedStores").value(1))
                .andExpect(jsonPath("$.content[0].lowestPriceStore").value("Estrela Supermercados Centro"));

        mvc.perform(get("/api/v1/catalog/items/{id}", coffee).param("cityId", PORTO_REAL.toString()))
                .andExpect(jsonPath("$.offers[*].storeId", contains(estrela.toString())));

        mvc.perform(get("/api/v1/catalog/items/{id}", coffee).param("cityId", ITATIAIA.toString()))
                .andExpect(jsonPath("$.offers[*].storeId", contains(atacadao.toString())));

        mvc.perform(get("/api/v1/catalog/items/{id}", coffee).param("cityId", ServedCity.BARRA_MANSA.id().toString()))
                .andExpect(jsonPath("$.offers", empty()));

        mvc.perform(get("/api/v1/comparisons/products")
                        .param("productId", PRODUCT.toString())
                        .param("cityId", PORTO_REAL.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stores.content[*].storeId", contains(estrela.toString())));
    }

    @Test
    void basicItemsAndTheShoppingListCompareTheDeliveringStoreToo() throws Exception {
        mvc.perform(get("/api/v1/basic-items").param("query", "arroz").param("cityId", PORTO_REAL.toString()))
                .andExpect(jsonPath("$[0].comparedStores").value(1));
        mvc.perform(get("/api/v1/basic-items").param("query", "arroz")
                        .param("cityId", ServedCity.BARRA_MANSA.id().toString()))
                .andExpect(jsonPath("$[0].comparedStores").value(0));

        SignedInAccounts accounts = new SignedInAccounts(mvc, json, jdbc, entityManager);
        Account account = accounts.free();
        String list = accounts.read(accounts.perform(post("/api/v1/shopping-lists")
                .content(accounts.write(Map.of("name", "Semana", "shoppingType", "WEEKLY"))), account)
                .andExpect(status().isCreated())).path("id").asString();
        accounts.perform(post("/api/v1/shopping-lists/{id}/items", list)
                .content(accounts.write(Map.of("productId", PRODUCT, "quantity", 2))), account)
                .andExpect(status().is2xxSuccessful());

        accounts.perform(get("/api/v1/comparisons/shopping-lists/{id}", list)
                .param("cityId", PORTO_REAL.toString()), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stores.content[*].storeId", contains(estrela.toString())))
                .andExpect(jsonPath("$.stores.content[0].subtotalKnown").value(20.00));
    }

    @Test
    void theDealsOfTheCityComeFromTheStoreThatDelivers() throws Exception {
        weekOfPrices();

        for (UUID city : List.of(QUATIS, PORTO_REAL)) {
            mvc.perform(get("/api/v1/deals").param("cityId", city.toString()))
                    .andExpect(jsonPath("$.deals.content[*].storeId", contains(estrela.toString())));
        }

        mvc.perform(get("/api/v1/deals").param("cityId", RESENDE.toString()))
                .andExpect(jsonPath("$.deals.content", empty()));
    }

    @Test
    void theCityPageSaysTheStoreIsInAnotherCityAndEntersTheSitemap() throws Exception {
        weekOfPrices();

        Document page = page("/ofertas/porto-real");

        assertThat(page.title()).isEqualTo("Ofertas de supermercado em Porto Real hoje | Gomo");
        assertThat(page.select("meta[name=description]").attr("content"))
                .startsWith("O que está abaixo do preço de sempre nos mercados que entregam em Porto Real agora");
        assertThat(page.select("#root main").text())
                .contains("Mercados comparados: Estrela Supermercados Centro (fica em Quatis, entrega em Porto Real). "
                        + "Confira a taxa e o pedido mínimo da entrega no site da loja.");
        assertThat(page.select("#root ol li").text()).contains("Fica em Quatis, entrega em Porto Real");
        assertThat(page.select("meta[name=robots]")).isEmpty();

        mvc.perform(get("/api/v1/sitemap.xml"))
                .andExpect(content().string(containsString("/ofertas/porto-real</loc>")))
                .andExpect(content().string(containsString("/ofertas/itatiaia</loc>")));
    }

    @Test
    void thePageOfTheStoresOwnCityDoesNotChange() throws Exception {
        weekOfPrices();

        Document page = page("/ofertas/quatis");

        assertThat(page.select("meta[name=description]").attr("content"))
                .startsWith("O que está abaixo do preço de sempre em Quatis em cada mercado agora");
        assertThat(page.select("#root main").text())
                .contains("Mercados comparados: Estrela Supermercados Centro.")
                .doesNotContain("Fica em");
    }

    @Test
    void theAlertOfTheCityFiresWithThePriceOfTheStoreThatDelivers() throws Exception {
        Account account = new SignedInAccounts(mvc, json, jdbc, entityManager).free();
        alert(account, PORTO_REAL);

        price(estrelaSource, estrela, "8.00", 0);

        mvc.perform(get("/api/v1/notifications").header(HttpHeaders.AUTHORIZATION, "Bearer " + account.token()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].storeId").value(estrela.toString()))
                .andExpect(jsonPath("$.content[0].cityId").value(PORTO_REAL.toString()));
    }

    @Test
    void theAlertOfAnotherCityStaysQuiet() throws Exception {
        Account account = new SignedInAccounts(mvc, json, jdbc, entityManager).free();
        alert(account, ITATIAIA);

        price(estrelaSource, estrela, "8.00", 0);

        mvc.perform(get("/api/v1/notifications").header(HttpHeaders.AUTHORIZATION, "Bearer " + account.token()))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    private List<UUID> storeIds(UUID cityId) {
        return stores.selectComparisonStores(cityId, null, 500).stream().map(StoreResponse::id).toList();
    }

    private Document page(String path) throws Exception {
        return Jsoup.parse(mvc.perform(get(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private void alert(Account account, UUID cityId) throws Exception {
        mvc.perform(post("/api/v1/alerts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + account.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                            "productId", PRODUCT,
                            "cityId", cityId,
                            "targetPrice", new BigDecimal("8.50")))))
                .andExpect(status().isCreated());
    }

    private void weekOfPrices() {
        for (int day = 1; day <= 8; day++) {
            price(estrelaSource, estrela, "13.00", day);
        }
    }

    private void price(UUID source, UUID store, String amount, int daysAgo) {
        prices.appendObservation(new PriceObservation(
            PRODUCT,
            store,
            source,
            "delivery-" + UUID.randomUUID(),
            new BigDecimal(amount),
            null,
            "BRL",
            Instant.now().minusSeconds(60 + daysAgo * 86_400L),
            null,
            null,
            StockAvailability.AVAILABLE));
    }

    private UUID source(String code) {
        UUID id = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO data_sources (id, code, name, base_url, enabled, verified_at, created_at)
                VALUES (?, ?, 'Fonte fictícia', 'https://source.example.test', TRUE, CURRENT_TIMESTAMP,
                        CURRENT_TIMESTAMP)
                """, id, code);

        return id;
    }

    private UUID store(UUID source, String reference, String name, UUID cityId) {
        UUID id = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO stores (id, supermarket_chain_id, city_id, name, active, source_id, source_reference,
                                    collected_at, updated_at)
                VALUES (?, '00000000-0000-0000-0000-000000000151', ?, ?, TRUE, ?, ?, CURRENT_TIMESTAMP,
                        CURRENT_TIMESTAMP)
                """, id, cityId, name, source, reference);

        return id;
    }

    private UUID catalogItem(String name) {
        UUID id = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO catalog_items (id, catalog_key, display_name, size_label, category,
                    representative_product_id, search_text, store_count, active, updated_at)
                VALUES (?, ?, ?, '500 g', 'Mercearia', ?, 'CAFE FICTICIO 500 G', 2, TRUE, ?)
                """, id, "SYNTHETIC|" + id, name, PRODUCT, Timestamp.from(Instant.now()));
        jdbc.update("INSERT INTO catalog_item_products (product_id, catalog_item_id) VALUES (?, ?)", PRODUCT, id);

        return id;
    }
}
