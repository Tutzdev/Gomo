package br.com.supermercados.prices.collection.vtex;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class VtexConfiguration {

    static final Duration DELAY = Duration.ofSeconds(1);

    private static final List<String> PREZUNIC_DEPARTMENTS = List.of(
        "mercearia",
        "carnes-e-aves",
        "peixaria",
        "hortifruti",
        "frios-e-laticinios",
        "padaria",
        "congelados",
        "saudaveis",
        "bebida-nao-alcoolica",
        "bebida-alcoolica",
        "limpeza",
        "higiene-e-beleza",
        "pet-shop");

    static final VtexStoreDefinition PREZUNIC = new VtexStoreDefinition(
        "prezunic_botafogo",
        "Prezunic",
        "Prezunic Botafogo",
        URI.create("https://www.prezunic.com.br"),
        "prezunic",
        "prezunicb731",
        "prezunicb731_B731",
        "22280-003",
        "260",
        "Rua General Polidoro, 260 - Botafogo",
        new BigDecimal("-22.956914"),
        new BigDecimal("-43.189114"),
        ServedCity.RIO_DE_JANEIRO,
        PREZUNIC_DEPARTMENTS);

    static final VtexStoreDefinition PREZUNIC_CAXIAS = new VtexStoreDefinition(
        "prezunic_caxias_centenario",
        "Prezunic",
        "Prezunic Caxias Centenário",
        URI.create("https://www.prezunic.com.br"),
        "prezunic",
        "prezunicb713",
        "prezunicb713_B713",
        "25025-010",
        "175",
        "Avenida Doutor Manoel Reis, 175 - Vila Centenário",
        new BigDecimal("-22.780257"),
        new BigDecimal("-43.309771"),
        ServedCity.DUQUE_DE_CAXIAS,
        PREZUNIC_DEPARTMENTS);

    static final VtexStoreDefinition PREZUNIC_FONSECA = new VtexStoreDefinition(
        "prezunic_fonseca",
        "Prezunic",
        "Prezunic Fonseca",
        URI.create("https://www.prezunic.com.br"),
        "prezunic",
        "prezunicb722",
        "prezunicb722_B722",
        "24120-192",
        "1012",
        "Alameda São Boaventura, 1012 - Fonseca",
        new BigDecimal("-22.881604"),
        new BigDecimal("-43.084705"),
        ServedCity.NITEROI,
        PREZUNIC_DEPARTMENTS);

    static final VtexStoreDefinition SAMS_CLUB = new VtexStoreDefinition(
        "sams_club_linha_amarela",
        "Sam's Club",
        "Sam's Club Linha Amarela (só para sócios)",
        URI.create("https://www.samsclub.com.br"),
        "samsclub",
        "samsclub6277",
        "samsclub6277_P6277_1",
        "20771-001",
        "345",
        "Rua Santiago Guerra, 345 - Cachambi",
        new BigDecimal("-22.884810"),
        new BigDecimal("-43.277380"),
        ServedCity.RIO_DE_JANEIRO,
        List.of(
            "mercearia",
            "mercearia-doce",
            "acougue",
            "hortifruti",
            "frios-e-laticinios",
            "padaria-e-confeitaria",
            "congelados",
            "saudaveis",
            "bebidas",
            "vinhos",
            "limpeza",
            "beleza-higiene-e-saude",
            "pet-shop"));

    @Bean
    @ConditionalOnProperty(name = "app.collection.prezunic.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector prezunicRioDeJaneiro(ObjectMapper mapper, Clock clock) {
        return new VtexCollector(PREZUNIC, mapper, clock, DELAY);
    }

    @Bean
    @ConditionalOnProperty(name = "app.collection.prezunic-caxias.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector prezunicDuqueDeCaxias(ObjectMapper mapper, Clock clock) {
        return new VtexCollector(PREZUNIC_CAXIAS, mapper, clock, DELAY);
    }

    @Bean
    @ConditionalOnProperty(name = "app.collection.prezunic-fonseca.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector prezunicNiteroi(ObjectMapper mapper, Clock clock) {
        return new VtexCollector(PREZUNIC_FONSECA, mapper, clock, DELAY);
    }

    @Bean
    @ConditionalOnProperty(name = "app.collection.sams-club.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector samsClubRioDeJaneiro(ObjectMapper mapper, Clock clock) {
        return new VtexCollector(SAMS_CLUB, mapper, clock, DELAY);
    }
}
