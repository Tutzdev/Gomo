package br.com.supermercados.prices.collection.instabuy;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class InstabuyConfiguration {

    static final Duration DELAY = Duration.ofSeconds(2);

    static final InstabuyStoreDefinition SUPERMERCADOS_365 = new InstabuyStoreDefinition(
        "supermercados_365_ano_bom",
        "365 Supermercados",
        "365 Supermercados Ano Bom",
        URI.create("https://365supermercados.com.br"),
        "365supermercados",
        "10.645.179/0005-11",
        "Av. Presidente Kennedy, 3360 - Ano Bom",
        new BigDecimal("-22.545165"),
        new BigDecimal("-44.1593072"),
        ServedCity.BARRA_MANSA);

    static final InstabuyStoreDefinition VENTURAO_VALENCA = new InstabuyStoreDefinition(
        "venturao_valenca",
        "Supermercado Venturão",
        "Supermercado Venturão Valença",
        URI.create("https://venturao.instabuy.app.br"),
        "venturao",
        "11.977.639/0001-48",
        "Av. Nilo Peçanha, 341 - Jardim Dona Angelina",
        new BigDecimal("-22.245638"),
        new BigDecimal("-43.7029251"),
        ServedCity.VALENCA);

    static final InstabuyStoreDefinition VENTURAO_BARRA_DO_PIRAI = new InstabuyStoreDefinition(
        "venturao_barra_do_pirai",
        "Supermercado Venturão",
        "Supermercado Venturão Barra do Piraí",
        URI.create("https://venturao2.instabuy.app.br"),
        "venturao2",
        "11.977.639/0002-29",
        "R. João Pessoa, 361 - Centro",
        new BigDecimal("-22.4650222"),
        new BigDecimal("-43.8235158"),
        ServedCity.BARRA_DO_PIRAI);

    @Bean
    SupermarketCollector supermercados365BarraMansa(ObjectMapper mapper, Clock clock) {
        return new InstabuyCollector(SUPERMERCADOS_365, mapper, clock, DELAY);
    }

    @Bean
    SupermarketCollector venturaoValenca(ObjectMapper mapper, Clock clock) {
        return new InstabuyCollector(VENTURAO_VALENCA, mapper, clock, DELAY);
    }

    @Bean
    SupermarketCollector venturaoBarraDoPirai(ObjectMapper mapper, Clock clock) {
        return new InstabuyCollector(VENTURAO_BARRA_DO_PIRAI, mapper, clock, DELAY);
    }
}
