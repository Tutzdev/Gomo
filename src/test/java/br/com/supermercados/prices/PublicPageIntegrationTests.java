package br.com.supermercados.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.price.PriceObservation;
import br.com.supermercados.prices.price.PriceService;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.support.PostgresTestDatabase;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql("/fixtures/catalog.sql")
@TestPropertySource(properties = "app.site-url=https://gomo.example.test")
class PublicPageIntegrationTests {

    private static final UUID SOURCE = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID STORE_A = UUID.fromString("00000000-0000-0000-0000-000000000201");
    private static final UUID STORE_B = UUID.fromString("00000000-0000-0000-0000-000000000202");
    private static final UUID PRODUCT_A = UUID.fromString("00000000-0000-0000-0000-000000000301");
    private static final UUID PRODUCT_B = UUID.fromString("00000000-0000-0000-0000-000000000302");

    private static final String SHELL = """
            <!doctype html>
            <html lang="pt-BR">
              <head>
                <script type="module" crossorigin src="/assets/index-abc.js"></script>
                <title>Gomo — compare preços de supermercado antes de comprar</title>
                <meta name="description" content="Descrição padrão">
                <meta property="og:title" content="Título padrão">
                <meta name="twitter:title" content="Título padrão">
              </head>
              <body>
                <div id="root"></div>
              </body>
            </html>
            """;

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PriceService prices;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws IOException {
        Path index = Files.createTempFile("gomo-index", ".html");
        Files.writeString(index, SHELL);
        index.toFile().deleteOnExit();

        PostgresTestDatabase.register(registry);
        registry.add("app.seo.index-file", index::toString);
    }

    @Test
    void productPageArrivesWithTitlePricesAndStructuredDataBeforeAnyJavaScript() throws Exception {
        UUID coffee = catalogItem(PRODUCT_A, "Café Fictício 500 g");
        price(PRODUCT_A, STORE_A, "cafe-a", "12.90");
        price(PRODUCT_A, STORE_B, "cafe-b", "14.50");
        String path = "/precos/cafe-ficticio-500-g-" + coffee;

        String html = mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andReturn().getResponse().getContentAsString();

        Document page = Jsoup.parse(html);

        assertThat(page.title()).isEqualTo("Café Fictício 500 g: preço em Rio de Janeiro | Gomo");
        assertThat(page.select("meta[name=description]")).hasSize(1);
        assertThat(page.select("meta[name=description]").attr("content"))
                .startsWith("Café Fictício 500 g: a partir de R$\u00a012,90 no Loja fictícia A.");
        assertThat(page.select("link[rel=canonical]").attr("href")).isEqualTo("https://gomo.example.test" + path);
        assertThat(page.select("meta[property=og:title]")).hasSize(1);
        assertThat(page.select("meta[name=robots]")).isEmpty();
        assertThat(page.select("#root h1").text()).isEqualTo("Café Fictício 500 g");
        assertThat(page.select("#root ol li h2").eachText())
                .containsExactly("Loja fictícia A (mais barato)", "Loja fictícia B");
        assertThat(page.select("script[type=application/ld+json]").html())
                .contains("\"@type\":\"Product\"", "\"lowPrice\":12.90", "\"highPrice\":14.50", "\"BreadcrumbList\"")
                .doesNotContain("availability");
        assertThat(page.select("script#gomo-state").html()).contains(coffee.toString(), "\"cities\"", "\"stores\"");
        assertThat(page.select("script[type=module]")).hasSize(1);
    }

    @Test
    void anOutdatedProductAddressMovesPermanentlyToTheCurrentName() throws Exception {
        UUID coffee = catalogItem(PRODUCT_A, "Café Fictício 500 g");
        price(PRODUCT_A, STORE_A, "cafe-a", "12.90");

        mvc.perform(get("/precos/nome-antigo-" + coffee))
                .andExpect(status().isMovedPermanently())
                .andExpect(header().string(
                    "Location",
                    "https://gomo.example.test/precos/cafe-ficticio-500-g-" + coffee));
    }

    @Test
    void unknownProductsAreARealNotFoundThatSearchEnginesDropFromTheIndex() throws Exception {
        mvc.perform(get("/precos/produto-que-nao-existe-" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("<meta name=\"robots\" content=\"noindex\">")))
                .andExpect(content().string(containsString("Produto não encontrado")));

        mvc.perform(get("/precos/sem-codigo"))
                .andExpect(status().isNotFound());
    }

    @Test
    void aProductWithoutCurrentPricesStaysOutOfTheIndex() throws Exception {
        UUID unpriced = catalogItem(PRODUCT_B, "Biscoito Fictício 100 g");

        mvc.perform(get("/precos/biscoito-ficticio-100-g-" + unpriced))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<meta name=\"robots\" content=\"noindex\">")))
                .andExpect(content().string(not(containsString("rel=\"canonical\""))));
    }

    @Test
    void dealsPageListsTheDealsWithLinksToEachProductPage() throws Exception {
        UUID coffee = coffeeOnSale();

        Document page = Jsoup.parse(mvc.perform(get("/ofertas"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());

        assertThat(page.title()).isEqualTo("Ofertas de supermercado da semana | Gomo");
        assertThat(page.select("link[rel=canonical]").attr("href")).isEqualTo("https://gomo.example.test/ofertas");
        assertThat(page.select("#root h1").text()).isEqualTo("Ofertas da semana");
        assertThat(page.select("nav[aria-label=Ofertas por cidade] a").eachAttr("href"))
                .containsExactly("/ofertas/rio-de-janeiro");
        assertThat(page.select("#root ol a").attr("href")).isEqualTo("/precos/cafe-ficticio-500-g-" + coffee);
        assertThat(page.select("script[type=application/ld+json]").html()).contains("\"ItemList\"");
        assertThat(page.select("script#gomo-state").html()).contains("\"deals\"", coffee.toString());
    }

    @Test
    void eachCityHasItsOwnDealsPage() throws Exception {
        UUID coffee = coffeeOnSale();

        Document page = Jsoup.parse(mvc.perform(get("/ofertas/rio-de-janeiro"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());

        assertThat(page.title()).isEqualTo("Ofertas de supermercado em Rio de Janeiro hoje | Gomo");
        assertThat(page.select("link[rel=canonical]").attr("href"))
                .isEqualTo("https://gomo.example.test/ofertas/rio-de-janeiro");
        assertThat(page.select("#root h1").text()).isEqualTo("Ofertas da semana em Rio de Janeiro");
        assertThat(page.select("#root main").text()).contains("Mercados comparados: Loja fictícia A.");
        assertThat(page.select("#root ol a").attr("href")).isEqualTo("/precos/cafe-ficticio-500-g-" + coffee);
        assertThat(page.select("script#gomo-state").html()).contains("\"deals\"", coffee.toString());
    }

    @Test
    void aCityWithPricesButNoDealsYetIsIndexedLikeTheSitemapSays() throws Exception {
        catalogItem(PRODUCT_A, "Café Fictício 500 g");
        price(PRODUCT_A, STORE_A, "cafe-a", "12.90");

        mvc.perform(get("/ofertas/rio-de-janeiro"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("noindex"))))
                .andExpect(content().string(containsString("Nenhuma oferta agora")));

        mvc.perform(get("/api/v1/sitemap.xml"))
                .andExpect(content().string(containsString("/ofertas/rio-de-janeiro</loc>")));
    }

    @Test
    void aCityWithoutCurrentPricesStaysOutOfTheIndexAndAnUnknownCityIsNotFound() throws Exception {
        mvc.perform(get("/ofertas/rio-de-janeiro"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<meta name=\"robots\" content=\"noindex\">")));

        mvc.perform(get("/ofertas/cidade-que-nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("<meta name=\"robots\" content=\"noindex\">")))
                .andExpect(content().string(containsString("Cidade não encontrada")));
    }

    @Test
    void scriptsInsideProductNamesCannotEscapeTheEmbeddedJson() throws Exception {
        UUID tricky = catalogItem(PRODUCT_A, "Biscoito </script><script>alert(1)</script>");
        price(PRODUCT_A, STORE_A, "tricky-a", "3.50");

        String html = mvc.perform(get("/precos/biscoito-script-script-alert-1-script-" + tricky))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html).doesNotContain("<script>alert(1)</script>");
        assertThat(Jsoup.parse(html).select("script")).hasSize(3);
    }

    private UUID coffeeOnSale() {
        UUID coffee = catalogItem(PRODUCT_A, "Café Fictício 500 g");

        for (int day = 1; day <= 8; day++) {
            price(PRODUCT_A, STORE_A, "deal-history-" + day, "10.00", Instant.now().minusSeconds(day * 86_400L));
        }

        price(PRODUCT_A, STORE_A, "deal-today", "8.50", Instant.now().minusSeconds(60));

        return coffee;
    }

    private UUID catalogItem(UUID productId, String name) {
        UUID id = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO catalog_items (id, catalog_key, display_name, size_label, category,
                    representative_product_id, search_text, store_count, active, updated_at)
                VALUES (?, ?, ?, '1 un', 'Mercearia', ?, ?, 2, TRUE, ?)
                """, id, "SYNTHETIC|" + id, name, productId, name.toUpperCase(), Timestamp.from(Instant.now()));
        jdbc.update("INSERT INTO catalog_item_products (product_id, catalog_item_id) VALUES (?, ?)", productId, id);

        return id;
    }

    private void price(UUID product, UUID store, String reference, String amount) {
        price(product, store, reference, amount, Instant.now().minusSeconds(60));
    }

    private void price(UUID product, UUID store, String reference, String amount, Instant collectedAt) {
        prices.appendObservation(new PriceObservation(product, store, SOURCE, reference, new BigDecimal(amount),
                null, "BRL", collectedAt, null, null, StockAvailability.AVAILABLE));
    }
}
