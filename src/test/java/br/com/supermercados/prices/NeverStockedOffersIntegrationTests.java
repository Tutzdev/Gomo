package br.com.supermercados.prices;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.basicitem.BasicItemLinker;
import br.com.supermercados.prices.basicitem.BasicItemService;
import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedCatalogIngestionService;
import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectionResult;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.store.MissingPriceReason;
import br.com.supermercados.prices.subscription.ComparisonAccess;
import br.com.supermercados.prices.support.PostgresTestDatabase;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class NeverStockedOffersIntegrationTests {

    private static final UUID VOLTA_REDONDA = UUID.fromString("5c4cb935-52e1-4bf8-8d17-902dc0837c66");

    private static final CollectorMetadata PONTE_ALTA = market("nagumo_delivery", "Nagumo Ponte Alta");
    private static final CollectorMetadata OTHER_NAGUMO = market("nagumo_delivery", "Nagumo Segunda Loja");
    private static final CollectorMetadata OTHER_CHAIN = market("synthetic_source", "Mercado Sintético");

    private static final String LAMP = "Luminária Sintética de Mesa";
    private static final String COFFEE = "Café Sintético 500g";
    private static final String ACEM = "Carne Bovina Acem Resfriada 1kg";

    private static final Instant FIRST = Instant.now().minus(Duration.ofHours(12));
    private static final Instant SECOND = FIRST.plus(Duration.ofHours(6));
    private static final Instant THIRD = SECOND.plus(Duration.ofHours(5));

    @Autowired
    CollectedCatalogIngestionService ingestion;

    @Autowired
    BasicItemLinker linker;

    @Autowired
    BasicItemService basicItems;

    @Autowired
    JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
    }

    @Test
    void anItemThatWasNeverInStockIsCountedAsSkippedAndNotStored() {
        CollectionResult result = ingestion.ingest(PONTE_ALTA, catalog(FIRST, outOfStock(LAMP), inStock(COFFEE)));

        assertThat(count("products")).isEqualTo(1);
        assertThat(count("product_source_references")).isEqualTo(1);
        assertThat(count("price_records")).isEqualTo(1);
        assertThat(count("collection_review_items")).isZero();

        assertThat(result.foundCount()).isEqualTo(2);
        assertThat(result.unavailableCount()).isEqualTo(1);
        assertThat(result.skippedCount()).isEqualTo(1);
        assertThat(result.errorCount()).isZero();
        assertThat(result.errorMessage()).isNull();
        assertThat(result.skipSummary()).isEqualTo("em falta e nunca esteve à venda nesta loja: 1");
    }

    @Test
    void aStoredProductThatWasNeverInStockGetsNoNewPrice() {
        ingestion.ingest(PONTE_ALTA, catalog(FIRST, outOfStock(ACEM)));
        jdbc.update("UPDATE products SET name = ?", LAMP);
        jdbc.update("UPDATE product_source_references SET source_reference = ?", reference(LAMP));

        CollectionResult result = ingestion.refreshExisting(PONTE_ALTA, catalog(SECOND, outOfStock(LAMP)));

        assertThat(result.updatedCount()).isZero();
        assertThat(result.skippedCount()).isEqualTo(1);
        assertThat(count("price_records")).isEqualTo(1);
    }

    @Test
    void aNewBasicItemOutOfStockIsStoredAndTheMarketIsShownAsOutOfStock() {
        CollectionResult first = ingestion.ingest(PONTE_ALTA, catalog(FIRST, outOfStock(ACEM)));
        linker.relink();

        CollectionResult second = ingestion.refreshExisting(PONTE_ALTA, catalog(SECOND, outOfStock(ACEM), inStock(COFFEE)));

        assertThat(first.createdCount()).isEqualTo(1);
        assertThat(second.updatedCount()).isEqualTo(2);
        assertThat(basicItems.compare("acem", VOLTA_REDONDA, null, ComparisonAccess.premiumAccess()).missingStores())
                .filteredOn(store -> store.storeId().equals(first.storeId()))
                .singleElement()
                .satisfies(store -> assertThat(store.reason()).isEqualTo(MissingPriceReason.OUT_OF_STOCK));
    }

    @Test
    void aProductLinkedToABasicItemIsStoredEvenWhenTheStoreRenamesIt() {
        ingestion.ingest(PONTE_ALTA, catalog(FIRST, outOfStock(ACEM)));
        linker.relink();
        jdbc.update("UPDATE product_source_references SET source_reference = ?", reference(LAMP));

        ingestion.refreshExisting(PONTE_ALTA, catalog(SECOND, outOfStock(LAMP)));

        assertThat(availabilities()).containsExactly("UNAVAILABLE", "UNAVAILABLE");
    }

    @Test
    void anItemThatLeavesTheShelfIsRecordedAsOutOfStockAndComesBackWithItsPrice() {
        ingestion.ingest(PONTE_ALTA, catalog(FIRST, inStock(LAMP)));

        ingestion.refreshExisting(PONTE_ALTA, catalog(SECOND, outOfStock(LAMP)));

        assertThat(currentAvailability()).isEqualTo("UNAVAILABLE");

        ingestion.refreshExisting(PONTE_ALTA, catalog(THIRD, inStock(LAMP)));

        assertThat(currentAvailability()).isEqualTo("AVAILABLE");
        assertThat(availabilities()).containsExactly("AVAILABLE", "UNAVAILABLE", "AVAILABLE");
        assertThat(count("products")).isEqualTo(1);
    }

    @Test
    void aSkippedItemIsStoredByTheFirstCollectionThatFindsItInStock() {
        ingestion.ingest(PONTE_ALTA, catalog(FIRST, outOfStock(LAMP)));

        CollectionResult result = ingestion.refreshExisting(PONTE_ALTA, catalog(SECOND, inStock(LAMP)));

        assertThat(result.createdCount()).isEqualTo(1);
        assertThat(result.updatedCount()).isEqualTo(1);
        assertThat(currentAvailability()).isEqualTo("AVAILABLE");
    }

    @Test
    void stockInOneStoreOfTheChainDoesNotCountForAnother() {
        ingestion.ingest(PONTE_ALTA, catalog(FIRST, inStock(LAMP)));

        CollectionResult result = ingestion.ingest(OTHER_NAGUMO, catalog(SECOND, outOfStock(LAMP)));

        assertThat(result.skippedCount()).isEqualTo(1);
        assertThat(count("price_records")).isEqualTo(1);
        assertThat(currentAvailability()).isEqualTo("AVAILABLE");
    }

    @Test
    void otherSourcesKeepStoringItemsThatArriveOutOfStock() {
        CollectionResult result = ingestion.ingest(OTHER_CHAIN, catalog(FIRST, outOfStock(LAMP)));
        CollectionResult refreshed = ingestion.refreshExisting(OTHER_CHAIN, catalog(SECOND, inStock(COFFEE)));

        assertThat(result.createdCount()).isEqualTo(1);
        assertThat(availabilities()).containsExactly("UNAVAILABLE");
        assertThat(refreshed.createdCount()).isZero();
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

    private List<String> availabilities() {
        return jdbc.queryForList("SELECT availability FROM price_records ORDER BY collected_at", String.class);
    }

    private String currentAvailability() {
        return jdbc.queryForObject("SELECT availability FROM latest_prices", String.class);
    }

    private static CollectorMetadata market(String sourceCode, String storeName) {
        return new CollectorMetadata(
            "synthetic_market",
            storeName,
            storeName,
            sourceCode,
            "Fonte sintética",
            "https://source.example.test",
            Instant.parse("2026-10-01T00:00:00Z"),
            storeName,
            "synthetic:chain",
            "synthetic:store:" + storeName,
            VOLTA_REDONDA);
    }

    private static CollectedCatalog catalog(Instant collectedAt, CollectedProduct... products) {
        CollectedStore store = new CollectedStore(
            "Loja Sintética",
            "Rua Sintética, 1 - Centro - Volta Redonda/RJ",
            null,
            null,
            true);

        return new CollectedCatalog(
            store,
            List.of(products),
            products.length,
            collectedAt,
            List.of());
    }

    private static CollectedProduct inStock(String name) {
        return product(name, StockAvailability.AVAILABLE);
    }

    private static CollectedProduct outOfStock(String name) {
        return product(name, StockAvailability.UNAVAILABLE);
    }

    private static CollectedProduct product(String name, StockAvailability availability) {
        return new CollectedProduct(
            reference(name),
            name,
            null,
            null,
            null,
            "Mercearia",
            new BigDecimal("39.90"),
            null,
            null,
            null,
            null,
            availability);
    }

    private static String reference(String name) {
        return "synthetic:product:" + name;
    }
}
