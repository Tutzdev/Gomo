package br.com.supermercados.prices.collection.instadelivery;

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
public class InstaDeliveryConfiguration {

    static final InstaDeliveryStoreDefinition DOIS_IRMAOS = new InstaDeliveryStoreDefinition(
        "dois_irmaos_santa_clara",
        "2 Irmãos Hortifruti",
        "2 Irmãos Hortifruti Santa Clara",
        "2irmaoshortifruti",
        "Rod. Pres. Getúlio Vargas, 1290 - Santa Clara",
        "Rod. Pres. Getúlio Vargas, 1290 - Santa Clara",
        Set.of(),
        ServedCity.BARRA_MANSA);

    @Bean
    SupermarketCollector doisIrmaosBarraMansa(ObjectMapper mapper, Clock clock) {
        return new InstaDeliveryCollector(DOIS_IRMAOS, mapper, clock, Duration.ofSeconds(1));
    }
}
