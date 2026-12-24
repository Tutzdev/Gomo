package br.com.supermercados.prices.collection.olaclick;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class OlaClickConfiguration {

    static final OlaClickStoreDefinition REZENDE = new OlaClickStoreDefinition(
        "rezende_vista_alegre",
        "Açougue Rezende",
        "Açougue Rezende Vista Alegre",
        URI.create("https://acouguerezende.ola.click"),
        "acouguerezende",
        "Av. Cristiano dos Reis Meireles Filho, 530 - Vista Alegre, Barra Mansa - RJ, 27320-010, Brasil",
        "Av. Cristiano dos Reis Meireles Filho, 530 - Vista Alegre",
        new BigDecimal("-22.5121310"),
        new BigDecimal("-44.1940383"),
        Set.of("kit", "assado-de-domingo"),
        ServedCity.BARRA_MANSA);

    @Bean
    SupermarketCollector rezendeBarraMansa(ObjectMapper mapper, Clock clock) {
        return new OlaClickCollector(REZENDE, mapper, clock, Duration.ofSeconds(1));
    }
}
