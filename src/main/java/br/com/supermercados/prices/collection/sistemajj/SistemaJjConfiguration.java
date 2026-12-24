package br.com.supermercados.prices.collection.sistemajj;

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
public class SistemaJjConfiguration {

    static final SistemaJjStoreDefinition BONS_AMIGOS = new SistemaJjStoreDefinition(
        "bons_amigos_pirai",
        "Bons Amigos",
        "Bons Amigos Centro",
        URI.create("https://bonsamigos.sistemajj.com.br"),
        "bonsamigos",
        "RUA BARAO DO PIRAI, 504",
        "27175-000",
        "Rua Barão do Piraí, 504 - Centro",
        ServedCity.PIRAI);

    @Bean
    SupermarketCollector bonsAmigosPirai(ObjectMapper mapper, Clock clock) {
        return new SistemaJjCollector(BONS_AMIGOS, mapper, clock, Duration.ofSeconds(1));
    }
}
