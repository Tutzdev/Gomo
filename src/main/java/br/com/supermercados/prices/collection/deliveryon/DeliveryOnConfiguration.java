package br.com.supermercados.prices.collection.deliveryon;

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
public class DeliveryOnConfiguration {

    static final DeliveryOnStoreDefinition VITORIA = new DeliveryOnStoreDefinition(
        "padaria_vitoria_barra_do_pirai",
        "Padaria Vitória",
        "Padaria Vitória Centro",
        "vitoria",
        "Rua Aureliano Garcia, 244 - Centro, Barra do Piraí",
        "Rua Aureliano Garcia, 244 - Centro",
        ServedCity.BARRA_DO_PIRAI);

    static final DeliveryOnStoreDefinition MERCADINHO = new DeliveryOnStoreDefinition(
        "mercadinho_delivery_valenca",
        "Mercadinho Delivery",
        "Mercadinho Delivery Centro",
        "mercadinho",
        "Praça Balbina Fonseca, 7, A/B - Centro, Valença",
        "Praça Balbina Fonseca, 7, A/B - Centro",
        ServedCity.VALENCA);

    static final DeliveryOnStoreDefinition JULINHO = new DeliveryOnStoreDefinition(
        "hortifruti_julinho_valenca",
        "Hortifruti do Julinho",
        "Hortifruti do Julinho Leve Mais Barroso",
        "mercearialevemais",
        "Rua do Barroso, 150 - Barroso, Valença",
        "Rua do Barroso, 150 - Barroso",
        ServedCity.VALENCA);

    static final DeliveryOnStoreDefinition BEIRA_RIO = new DeliveryOnStoreDefinition(
        "acougue_beira_rio_barra_do_pirai",
        "Açougue Beira Rio",
        "Açougue Beira Rio Centro",
        "beirario",
        "Avenida Ramiro Jaime da Fonseca, 32 - Centro, Barra do Piraí",
        "Avenida Ramiro Jaime da Fonseca, 32 - Centro",
        ServedCity.BARRA_DO_PIRAI);

    @Bean
    SupermarketCollector padariaVitoriaBarraDoPirai(ObjectMapper mapper, Clock clock) {
        return new DeliveryOnCollector(VITORIA, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    SupermarketCollector mercadinhoDeliveryValenca(ObjectMapper mapper, Clock clock) {
        return new DeliveryOnCollector(MERCADINHO, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    SupermarketCollector hortifrutiJulinhoValenca(ObjectMapper mapper, Clock clock) {
        return new DeliveryOnCollector(JULINHO, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    SupermarketCollector acougueBeiraRioBarraDoPirai(ObjectMapper mapper, Clock clock) {
        return new DeliveryOnCollector(BEIRA_RIO, mapper, clock, Duration.ofSeconds(1));
    }
}
