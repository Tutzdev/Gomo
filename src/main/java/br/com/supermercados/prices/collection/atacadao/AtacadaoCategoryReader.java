package br.com.supermercados.prices.collection.atacadao;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.supermercados.prices.collection.CatalogCheckpoint;
import br.com.supermercados.prices.collection.atacadao.AtacadaoPageReader.Page;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@RequiredArgsConstructor
final class AtacadaoCategoryReader {

    static final int PAGE_SIZE = 20;
    static final int PUBLIC_LIMIT = 1000;

    private static final Logger LOGGER = LoggerFactory.getLogger(AtacadaoCategoryReader.class);
    private static final String MAIN_PAGES = "recovered-page";
    private static final String COMPLETION_PAGES = "completion-page";
    private static final int LOG_INTERVAL = 400;

    private final AtacadaoStoreDefinition store;
    private final AtacadaoPageReader pages;
    private final CatalogCheckpoint checkpoint;
    private final List<Map<String, String>> region;
    private final AtacadaoProductParser parser = new AtacadaoProductParser();

    CatalogCheckpoint.Category read(JsonNode category) {
        return readCategory(category).toCategory();
    }

    private AtacadaoCategoryReading readCategory(JsonNode category) {
        String path = path(category);
        AtacadaoCategoryReading reading = new AtacadaoCategoryReading(path);
        Optional<Page> firstPage = readPage(reading, path, MAIN_PAGES, 0);

        if (firstPage.isEmpty()) {return reading;}

        if (!needsSubcategories(firstPage.get(), category)) {
            readPages(reading, path, MAIN_PAGES);
            return reading;
        }

        List<String> missingInSubcategories = readSubcategories(reading, category);
        reading.informTotal(firstPage.get().total());

        if (firstPage.get().total() < 0) {
            reading.warn("Categoria " + path + " sem total informado; não há como confirmar a leitura completa.");
            missingInSubcategories.forEach(reading::warn);

            return reading;
        }

        if (!reading.isComplete()) {readPages(reading, path, COMPLETION_PAGES);}

        return reading;
    }

    private static boolean needsSubcategories(Page firstPage, JsonNode category) {
        boolean unreliable = firstPage.total() > PUBLIC_LIMIT || !firstPage.warnings().isEmpty();

        return unreliable && !category.path("subCategories").isEmpty();
    }

    private List<String> readSubcategories(AtacadaoCategoryReading reading, JsonNode category) {
        List<String> missing = new ArrayList<>();

        for (JsonNode child : category.path("subCategories")) {
            try {
                AtacadaoCategoryReading subcategory = readCategory(child);
                reading.merge(subcategory);
                subcategory.missingRecords().ifPresent(missing::add);
            } catch (RuntimeException exception) {
                reading.warn("Subcategoria " + child.path("href").asString() + ": " + exception.getMessage());
            }
        }

        return missing;
    }

    private void readPages(AtacadaoCategoryReading reading, String path, String pageKind) {
        int expected = -1;

        for (int offset = 0; offset < PUBLIC_LIMIT; offset += PAGE_SIZE) {
            if (expected >= 0 && (offset >= expected || reading.isComplete())) {return;}

            Optional<Page> result = readPage(reading, path, pageKind, offset);

            if (result.isEmpty()) {return;}

            Page page = result.get();
            boolean totalChanged = expected >= 0 && page.total() >= 0 && expected != page.total();
            reading.informTotal(page.total());

            if (totalChanged) {
                reading.warn("Total de " + path + " mudou durante a coleta; ofertas já recebidas preservadas.");
                return;
            }

            if (page.total() >= 0) {expected = page.total();}

            page.warnings().forEach(warning -> reading.warn(path + ": " + warning));
            page.edges().forEach(edge -> reading.add(edge.path("node"), parser, store.seller()));

            if (offset % LOG_INTERVAL == 0) {
                LOGGER.info(
                    "{}: {} página em {}, total {}",
                    store.name(),
                    path,
                    offset,
                    expected);
            }
        }
    }

    private Optional<Page> readPage(
        AtacadaoCategoryReading reading,
        String path,
        String pageKind,
        int offset) {

        try {
            return Optional.of(checkpoint.category(
                path + ":" + pageKind + ":" + offset,
                Page.class,
                () -> pages.read(facets(path), offset, PAGE_SIZE)));
        } catch (RuntimeException exception) {
            reading.warn("Categoria " + path + " interrompida na posição " + offset
                    + ": " + exception.getMessage());

            return Optional.empty();
        }
    }

    private List<Map<String, String>> facets(String path) {
        List<Map<String, String>> facets = new ArrayList<>();
        String[] parts = path.substring(1).split("/");

        for (int index = 0; index < parts.length; index++) {
            facets.add(Map.of("key", "category-" + (index + 1), "value", parts[index]));
        }

        facets.addAll(region);

        return facets;
    }

    private static String path(JsonNode category) {
        String path = URI.create(category.path("href").asString().strip()).getPath();

        if (!path.matches("/[a-z0-9/-]+")) {throw new IllegalStateException("Categoria inválida");}

        return path;
    }
}
