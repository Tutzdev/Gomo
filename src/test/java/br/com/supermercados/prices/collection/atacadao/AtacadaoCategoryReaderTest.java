package br.com.supermercados.prices.collection.atacadao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.supermercados.prices.collection.CatalogCheckpoint;
import br.com.supermercados.prices.collection.CollectedCatalog;
import br.com.supermercados.prices.collection.CollectedProduct;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class AtacadaoCategoryReaderTest {

    private static final String CHECKPOINTS = "gomo.collection.checkpoints";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T18:00:00Z"), ZoneOffset.UTC);

    private final ObjectMapper mapper = new ObjectMapper();
    private final AtacadaoPageReader pages = mock(AtacadaoPageReader.class);
    private final Map<String, List<Integer>> skusByPath = new HashMap<>();

    @TempDir
    Path directory;

    private String previousDirectory;

    @BeforeEach
    void setUp() {
        previousDirectory = System.getProperty(CHECKPOINTS);
        System.setProperty(CHECKPOINTS, directory.toString());

        when(pages.read(any(), anyInt(), anyInt())).thenAnswer(call ->
                page(call.getArgument(0), call.getArgument(1), call.getArgument(2)));
    }

    @AfterEach
    void restoreCheckpointDirectory() {
        if (previousDirectory == null) {System.clearProperty(CHECKPOINTS);}
        else {System.setProperty(CHECKPOINTS, previousDirectory);}
    }

    @Test
    void doesNotReadTheDepartmentPagesWhenTheSubcategoriesCoverIt() {
        skusByPath.put("mercearia", range(0, 1100));
        skusByPath.put("mercearia/graos", range(0, 600));
        skusByPath.put("mercearia/massas", range(600, 1100));

        CatalogCheckpoint.Category result = read("graos", "massas");

        assertThat(result.found()).isEqualTo(1100);
        assertThat(result.products()).hasSize(1100);
        assertThat(result.warnings()).isEmpty();
        verify(pages).read(facets("mercearia"), 0, 20);
        verify(pages, never()).read(facets("mercearia"), 20, 20);
    }

    @Test
    void completesWithTheDepartmentPagesWhatTheSubcategoriesLeaveOut() {
        skusByPath.put("mercearia", range(0, 1100));
        skusByPath.put("mercearia/graos", range(40, 1000));
        skusByPath.put("mercearia/massas", range(1000, 1100));

        CatalogCheckpoint.Category result = read("graos", "massas");

        assertThat(result.found()).isEqualTo(1100);
        assertThat(result.products())
                .hasSize(1100)
                .extracting(CollectedProduct::sourceReference)
                .doesNotHaveDuplicates();

        assertThat(result.warnings()).isEmpty();
        verify(pages).read(facets("mercearia"), 20, 20);
        verify(pages, never()).read(facets("mercearia"), 40, 20);
    }

    @Test
    void countsRepeatedRecordsOnlyOnceIncludingTheRejectedOnes() {
        skusByPath.put("mercearia", range(-1, 1100));
        skusByPath.put("mercearia/graos", range(-1, 700));
        skusByPath.put("mercearia/massas", concat(range(-1, 100), range(700, 1100)));

        CatalogCheckpoint.Category result = read("graos", "massas");

        assertThat(result.found()).isEqualTo(1101);
        assertThat(result.products()).hasSize(1100);

        assertThat(result.warnings())
                .singleElement()
                .satisfies(warning -> assertThat(CollectedCatalog.isSkippedProduct(warning)).isTrue());
    }

    @Test
    void warnsAboutWhatIsStillMissingAfterThePublicLimit() {
        skusByPath.put("mercearia", range(0, 1500));
        skusByPath.put("mercearia/graos", range(0, 900));

        CatalogCheckpoint.Category result = read("graos");

        assertThat(result.found()).isEqualTo(1000);

        assertThat(result.warnings())
                .singleElement()
                .satisfies(warning -> {
                    assertThat(warning).contains(
                        "total informado 1500",
                        "lidos 1000",
                        "faltam 500");

                    assertThat(CollectedCatalog.isSkippedProduct(warning)).isFalse();
                });

        verify(pages).read(facets("mercearia"), 980, 20);
        verify(pages, never()).read(any(), eq(1000), anyInt());
    }

    @Test
    void dropsTheSubcategoryWarningWhenTheDepartmentFillsTheGap() {
        List<Integer> crowdedSubcategory = range(0, 1010);
        skusByPath.put("mercearia/graos", crowdedSubcategory);
        skusByPath.put("mercearia", concat(range(1000, 1010), range(0, 1000)));

        CatalogCheckpoint.Category result = read("graos");

        assertThat(result.found()).isEqualTo(1010);
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    void warnsAboutALargeCategoryWithoutSubcategories() {
        skusByPath.put("mercearia", range(0, 1001));

        CatalogCheckpoint.Category result = read();

        assertThat(result.found()).isEqualTo(1000);

        assertThat(result.warnings())
                .singleElement()
                .asString()
                .contains("total informado 1001", "lidos 1000", "faltam 1");

        verify(pages, never()).read(any(), eq(1000), anyInt());
    }

    @Test
    void readsAFreshTotalBeforeCompletingTheDepartment() {
        skusByPath.put("mercearia", range(0, 1100));
        skusByPath.put("mercearia/graos", range(30, 600));
        skusByPath.put("mercearia/massas", range(600, 1080));

        doAnswer(call -> page(call.getArgument(0), 0, 20))
                .doAnswer(call -> {
                    skusByPath.put("mercearia", range(0, 1080));
                    return page(call.getArgument(0), 0, 20);
                })
                .when(pages)
                .read(eq(facets("mercearia")), eq(0), anyInt());

        CatalogCheckpoint.Category result = read("graos", "massas");

        assertThat(result.found()).isEqualTo(1080);
        assertThat(result.warnings()).isEmpty();
        verify(pages, times(2)).read(facets("mercearia"), 0, 20);
    }

    @Test
    void keepsTheMissingRecordsVisibleWhenTheCompletionIsInterrupted() {
        skusByPath.put("mercearia", range(0, 1100));
        skusByPath.put("mercearia/graos", range(100, 1100));

        doThrow(new IllegalStateException("Fonte respondeu HTTP 403"))
                .when(pages)
                .read(eq(facets("mercearia")), eq(20), anyInt());

        CatalogCheckpoint.Category result = read("graos");

        assertThat(result.found()).isEqualTo(1020);

        assertThat(result.warnings())
                .anyMatch(warning -> warning.contains("interrompida na posição 20") && warning.contains("403"))
                .anyMatch(warning -> warning.contains("faltam 80"));
    }

    private CatalogCheckpoint.Category read(String... subcategories) {
        List<Map<String, String>> children = new ArrayList<>();

        for (String subcategory : subcategories) {
            children.add(Map.of("href", "/mercearia/" + subcategory));
        }

        JsonNode category = mapper.valueToTree(Map.of("href", "/mercearia", "subCategories", children));

        return new AtacadaoCategoryReader(
            AtacadaoStoreDefinition.RESENDE,
            pages,
            new CatalogCheckpoint("atacadao_test", CLOCK, mapper),
            List.of()).read(category);
    }

    private AtacadaoPageReader.Page page(List<Map<String, String>> facets, int offset, int size) {
        String path = String.join("/", facets.stream().map(facet -> facet.get("value")).toList());
        List<Integer> skus = skusByPath.get(path);
        int end = Math.min(offset + size, skus.size());

        List<JsonNode> edges = skus.subList(Math.min(offset, end), end).stream()
                .map(this::edge)
                .toList();

        return new AtacadaoPageReader.Page(skus.size(), edges, List.of());
    }

    private JsonNode edge(int sku) {
        String unit = sku < 0 ? "kg" : "un";

        return mapper.readTree("""
                {"node":{"sku":"%d","slug":"produto-%d","name":"Produto %d 1kg","measurementUnit":"%s",
                 "unitMultiplier":1,"offers":{"offers":[
                   {"price":2.89,"minQuantity":1,"seller":{"identifier":"atacadaobr207"}}]}}}
                """.formatted(sku, sku, sku, unit));
    }

    private static List<Map<String, String>> facets(String path) {
        return List.of(Map.of("key", "category-1", "value", path));
    }

    private static List<Integer> range(int start, int end) {
        return IntStream.range(start, end).boxed().toList();
    }

    private static List<Integer> concat(List<Integer> first, List<Integer> second) {
        List<Integer> all = new ArrayList<>(first);
        all.addAll(second);

        return all;
    }
}
