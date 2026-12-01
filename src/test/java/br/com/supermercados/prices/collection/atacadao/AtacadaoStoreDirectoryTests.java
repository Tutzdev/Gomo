package br.com.supermercados.prices.collection.atacadao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.collection.CollectionCatalogService;
import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;
import br.com.supermercados.prices.support.PostgresTestDatabase;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AtacadaoStoreDirectoryTests {

    private static final UUID VOLTA_REDONDA = UUID.fromString("5c4cb935-52e1-4bf8-8d17-902dc0837c66");

    @Autowired CollectionCatalogService catalogs;
    @Autowired @Qualifier("atacadaoVoltaRedonda") SupermarketCollector collector;
    @Autowired @Qualifier("atacadaoResende") SupermarketCollector resende;
    @Autowired Clock clock;
    @Autowired JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
    }

    @Test
    void onlineCollectorFindsTheUnitRegisteredByTheDirectoryWithoutDuplicatingIt() {
        assertThatThrownBy(() -> catalogs.ensureCatalog(collector.metadata(), null, clock.instant()))
                .hasMessageContaining("Diretório verificado da unidade ausente");

        var directory = new AtacadaoStoreDirectory(catalogs, clock);
        directory.run(null);
        directory.run(null);
        var catalog = catalogs.ensureCatalog(collector.metadata(), null, clock.instant());

        var unit = jdbc.queryForMap("""
                SELECT s.name, s.city_id, s.active, s.source_reference, d.code
                FROM stores s JOIN data_sources d ON d.id = s.source_id WHERE s.id = ?""", catalog.storeId());
        assertThat(unit).containsEntry("name", "Atacadão São Geraldo").containsEntry("city_id", VOLTA_REDONDA)
                .containsEntry("active", true).containsEntry("source_reference", "atacadao:store:815")
                .containsEntry("code", "atacadao_reviewed_flyers");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stores WHERE source_reference = 'atacadao:store:815'",
                Integer.class)).isOne();
    }

    @Test
    void resendeIsAnotherStoreOfTheSameChain() {
        new AtacadaoStoreDirectory(catalogs, clock).run(null);

        var saoGeraldoId = catalogs.ensureCatalog(collector.metadata(), null, clock.instant()).storeId();
        var resendeId = catalogs.ensureCatalog(resende.metadata(), null, clock.instant()).storeId();
        var unit = jdbc.queryForMap("SELECT name, city_id, address FROM stores WHERE id = ?", resendeId);

        assertThat(resendeId).isNotEqualTo(saoGeraldoId);

        assertThat(unit)
                .containsEntry("name", "Atacadão Resende")
                .containsEntry("city_id", ServedCity.RESENDE.id())
                .containsEntry("address", "Av. Francisco Fortes Filho, 5 - Jardim Aliança - Resende/RJ");

        assertThat(jdbc.queryForObject(
                "SELECT count(DISTINCT supermarket_chain_id) FROM stores WHERE id IN (?, ?)",
                Integer.class,
                saoGeraldoId,
                resendeId)).isOne();
    }
}
