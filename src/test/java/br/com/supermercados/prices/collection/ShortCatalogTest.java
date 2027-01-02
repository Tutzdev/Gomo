package br.com.supermercados.prices.collection;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

class ShortCatalogTest {

    @Test
    void flagsACatalogBelowHalfOfTheUsualSize() {
        CollectedCatalog flagged = ShortCatalog.flag(catalog(947), 4873);

        assertThat(flagged.foundCount()).isEqualTo(947);
        assertThat(flagged.warnings()).containsExactly(
            "Catálogo curto: 947 itens, contra até 4873 nos últimos dias.",
            "Aviso da fonte");
    }

    @Test
    void keepsACatalogOfAtLeastHalfOfTheUsualSize() {
        CollectedCatalog catalog = catalog(4070);

        assertThat(ShortCatalog.flag(catalog, 6416)).isSameAs(catalog);
        assertThat(ShortCatalog.flag(catalog, 8140)).isSameAs(catalog);
    }

    @Test
    void keepsTheFirstCatalogOfAMarket() {
        CollectedCatalog catalog = catalog(10);

        assertThat(ShortCatalog.flag(catalog, 0)).isSameAs(catalog);
    }

    private static CollectedCatalog catalog(int found) {
        return new CollectedCatalog(
            new CollectedStore("Rua de teste", null, BigDecimal.ZERO, BigDecimal.ZERO, true),
            List.of(),
            found,
            Instant.EPOCH,
            List.of("Aviso da fonte"));
    }
}
