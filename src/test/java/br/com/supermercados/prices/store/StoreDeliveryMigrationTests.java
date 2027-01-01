package br.com.supermercados.prices.store;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import br.com.supermercados.prices.support.PostgresTestDatabase;

@SpringBootTest
@ActiveProfiles("test")
class StoreDeliveryMigrationTests {

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    private final String schema = "delivery_" + UUID.randomUUID().toString().replace("-", "");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
    }

    @AfterEach
    void dropSchema() {
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
    }

    @Test
    void storesAlreadyCollectedStartDeliveringWithTheMigration() {
        migrate("69");
        collect("estrela_quatis_catalog", "mercafacil:1", "Quatis");
        collect("atacadao_reviewed_flyers", "atacadao:store:207", "Resende");
        collect("pame_santo_agostinho_catalog", "mercafacil:1", "Volta Redonda");

        migrate("70");

        assertThat(deliveries()).containsExactly("Quatis > Porto Real", "Resende > Itatiaia");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM " + schema + ".stores WHERE active", Integer.class))
                .isEqualTo(3);
    }

    @Test
    void inANewDatabaseTheDeliveryWaitsForTheStoreToBeCollected() {
        migrate("70");

        assertThat(deliveries()).isEmpty();

        collect("estrela_quatis_catalog", "mercafacil:1", "Quatis");

        assertThat(deliveries()).containsExactly("Quatis > Porto Real");
    }

    @Test
    void niteroiAndSaoGoncaloDeliverToEachOther() {
        migrate("73");
        collect("prezunic_online", "prezunic:store:prezunicb722", "Niterói");
        collect("atacadao_reviewed_flyers", "atacadao:store:681", "São Gonçalo");

        assertThat(deliveries()).containsExactly("Niterói > São Gonçalo", "São Gonçalo > Niterói");
    }

    private void migrate(String version) {
        Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .target(MigrationVersion.fromVersion(version))
                .load()
                .migrate();
    }

    private void collect(String sourceCode, String reference, String cityName) {
        UUID sourceId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO %s.data_sources (id, code, name, base_url, enabled, verified_at, created_at)
                VALUES (?, ?, 'Fonte fictícia', 'https://source.example.test', TRUE, CURRENT_TIMESTAMP,
                        CURRENT_TIMESTAMP)
                """.formatted(schema), sourceId, sourceCode);
        jdbc.update("""
                INSERT INTO %s.supermarket_chains (id, name, source_id, source_reference, collected_at, updated_at)
                VALUES (?, 'Rede fictícia', ?, 'chain', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """.formatted(schema), chainId, sourceId);
        jdbc.update("""
                INSERT INTO %1$s.stores (id, supermarket_chain_id, city_id, name, active, source_id, source_reference,
                                         collected_at, updated_at)
                SELECT ?, ?, id, 'Loja fictícia', TRUE, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
                FROM %1$s.cities WHERE name = ?
                """.formatted(schema), UUID.randomUUID(), chainId, sourceId, reference, cityName);
    }

    private List<String> deliveries() {
        return jdbc.queryForList("""
                SELECT origin.name || ' > ' || destination.name
                FROM %1$s.store_deliveries delivery
                JOIN %1$s.stores store ON store.id = delivery.store_id
                JOIN %1$s.cities origin ON origin.id = store.city_id
                JOIN %1$s.cities destination ON destination.id = delivery.city_id
                ORDER BY 1
                """.formatted(schema), String.class);
    }
}
