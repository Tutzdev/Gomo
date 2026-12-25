package br.com.supermercados.prices.collection.atacadao;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Optional;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SourceRedirectedException;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
final class AtacadaoDepartments {

    private static final Logger LOGGER = LoggerFactory.getLogger(AtacadaoDepartments.class);
    private static final String SAVED_MENU = "/collectors/atacadao-departments.json";

    private final PublicCatalogHttp http;
    private final ObjectMapper mapper;
    private final URI menuPage;

    JsonNode read() {
        return publishedMenu().orElseGet(this::savedMenu);
    }

    private Optional<JsonNode> publishedMenu() {
        String html;

        try {
            html = http.get(menuPage);
        } catch (SourceRedirectedException exception) {
            LOGGER.info("Menu Atacadão desviado para outro site; uso da cópia salva: {}", exception.getMessage());
            return Optional.empty();
        }

        var script = Jsoup.parse(html).selectFirst("script#__NEXT_DATA__");

        if (script == null) {return menuNotFound();}

        JsonNode menu = mapper.readTree(script.data()).path("props").path("pageProps")
                .path("cmsMenuCategory").path("menu").path("menuCategories").path("menuItems");

        return menu.isArray() && !menu.isEmpty() ? Optional.of(menu) : menuNotFound();
    }

    private static Optional<JsonNode> menuNotFound() {
        LOGGER.warn("Menu Atacadão ausente na página; uso da cópia salva");
        return Optional.empty();
    }

    private JsonNode savedMenu() {
        try (InputStream input = AtacadaoDepartments.class.getResourceAsStream(SAVED_MENU)) {
            return mapper.readTree(input);
        } catch (IOException exception) {
            throw new UncheckedIOException("Cópia dos departamentos Atacadão ilegível", exception);
        }
    }
}
