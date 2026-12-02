package br.com.supermercados.prices.collection.instadelivery;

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
import tools.jackson.databind.ObjectMapper;

class InstaDeliveryCollectorTest {

    private static final Instant NOW = Instant.parse("2026-12-02T17:40:00Z");

    private final ObjectMapper mapper = new ObjectMapper();

    private final InstaDeliveryCollector collector = new InstaDeliveryCollector(
        InstaDeliveryConfiguration.DOIS_IRMAOS,
        mapper,
        Clock.systemUTC(),
        Duration.ZERO);

    @Test
    void doisIrmaosIsAGreengrocerInBarraMansa() {
        CollectedCatalog catalog = read();

        assertThat(collector.metadata().cityId()).isEqualTo(ServedCity.BARRA_MANSA.id());
        assertThat(collector.metadata().storeSourceReference()).isEqualTo("instadelivery:2irmaoshortifruti");
        assertThat(catalog.store().address()).isEqualTo("Rod. Pres. Getúlio Vargas, 1290 - Santa Clara - Barra Mansa/RJ");
        assertThat(catalog.collectedAt()).isEqualTo(NOW);
        assertThat(catalog.foundCount()).isEqualTo(87);
    }

    @Test
    void readsTheCatalogFromThePublicStoreApi() {
        assertThat(InstaDeliveryConfiguration.DOIS_IRMAOS.catalog())
                .hasToString("https://app.instadelivery.com.br/api/stores/by-slug/2irmaoshortifruti");
    }

    @Test
    void itemsSoldByWeightKeepThePriceOfOneKilogram() {
        CollectedProduct tomato = product("Tomate (preço de 1 kg)");

        assertThat(tomato.regularPrice()).isEqualByComparingTo("20.99");
        assertThat(tomato.promotionalPrice()).isNull();
        assertThat(tomato.category()).isEqualTo("Legumes");
        assertThat(tomato.sourceReference()).startsWith("instadelivery:2irmaoshortifruti:product:");
    }

    @Test
    void packagedItemsKeepTheMeasureFromTheName() {
        assertThat(product("Pó café Favorito 500G").regularPrice()).isEqualByComparingTo("38.99");
        assertThat(product("Leite Saquinho 1L").regularPrice()).isEqualByComparingTo("5.90");
    }

    @Test
    void publishesAnItemWithoutMeasureWithTheNameAndPriceOfTheStore() {
        assertThat(product("Quiabo Bandeja").regularPrice()).isEqualByComparingTo("6.49");
        assertThat(product("Abacaxi").regularPrice()).isEqualByComparingTo("5.99");
        assertThat(product("Queijo Minas Pequeno").regularPrice()).isEqualByComparingTo("14.99");
        assertThat(product("Pão sal").regularPrice()).isEqualByComparingTo("0.90");
        assertThat(read().products()).hasSize(87);

        assertThat(read().warnings()).noneMatch(warning -> warning.endsWith("Sem peso ou medida clara"));
    }

    @Test
    void refusesTheCatalogWhenTheStoreAddressChanges() {
        String moved = fixture().replace("Rod. Pres. Getúlio Vargas, 1290", "Rua Nova, 1");

        assertThatThrownBy(() -> collector.read(new InstaDeliveryCatalog(moved, mapper), NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("identidade");
    }

    private CollectedProduct product(String name) {
        return read().products().stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private CollectedCatalog read() {
        return collector.read(new InstaDeliveryCatalog(fixture(), mapper), NOW);
    }

    private static String fixture() {
        try (InputStream input = InstaDeliveryCollectorTest.class
                .getResourceAsStream("/collectors/regional/2irmaos-store.json")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
