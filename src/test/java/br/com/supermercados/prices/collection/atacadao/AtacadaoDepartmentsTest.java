package br.com.supermercados.prices.collection.atacadao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.supermercados.prices.collection.PublicCatalogHttp;
import br.com.supermercados.prices.collection.SourceRedirectedException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class AtacadaoDepartmentsTest {

    private static final URI MENU_PAGE = URI.create("https://example.test/limpeza");

    private static final String PUBLISHED_MENU = """
            <script id="__NEXT_DATA__" type="application/json">
            {"props":{"pageProps":{"cmsMenuCategory":{"menu":{"menuCategories":{"menuItems":[
              {"href":"/novidades"}]}}}}}}
            </script>
            """;

    private static final String NEW_SITE_PAGE = """
            <script id="__NEXT_DATA__" type="application/json">{"props":{"pageProps":{"globalSections":{}}}}</script>
            """;

    private final PublicCatalogHttp http = mock(PublicCatalogHttp.class);
    private final AtacadaoDepartments departments = new AtacadaoDepartments(http, new ObjectMapper(), MENU_PAGE);

    @Test
    void readsTheMenuPublishedByTheSite() {
        when(http.get(MENU_PAGE)).thenReturn(PUBLISHED_MENU);

        assertThat(paths(departments.read())).containsExactly("/novidades");
    }

    @Test
    void usesTheSavedMenuWhenThePageIsRedirectedToTheNewSite() {
        when(http.get(MENU_PAGE)).thenThrow(new SourceRedirectedException("Fonte respondeu HTTP 302"));

        assertThat(paths(departments.read())).hasSize(17).contains("/mercearia", "/bebidas", "/hortifruti");
        verify(http, times(1)).get(MENU_PAGE);
    }

    @Test
    void usesTheSavedMenuWhenThePageNoLongerCarriesIt() {
        when(http.get(MENU_PAGE)).thenReturn(NEW_SITE_PAGE, "<html></html>");

        assertThat(paths(departments.read())).hasSize(17);
        assertThat(paths(departments.read())).hasSize(17);
    }

    @Test
    void doesNotHideAnAccessRefusal() {
        when(http.get(MENU_PAGE)).thenThrow(new IllegalStateException("Fonte respondeu HTTP 403"));

        assertThatThrownBy(departments::read).hasMessageContaining("403");
    }

    private static List<String> paths(JsonNode menu) {
        List<String> paths = new ArrayList<>();
        menu.forEach(department -> paths.add(AtacadaoCategoryReader.path(department)));

        return paths;
    }
}
