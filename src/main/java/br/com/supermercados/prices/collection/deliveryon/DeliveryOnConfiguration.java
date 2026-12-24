package br.com.supermercados.prices.collection.deliveryon;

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
public class DeliveryOnConfiguration {

    static final DeliveryOnStoreDefinition VITORIA = new DeliveryOnStoreDefinition(
        "padaria_vitoria_barra_do_pirai",
        "Padaria Vitória",
        "Padaria Vitória Centro",
        "vitoria",
        "Rua Aureliano Garcia, 244 - Centro, Barra do Piraí",
        "Rua Aureliano Garcia, 244 - Centro",
        DeliveryOnFilter.NONE,
        ServedCity.BARRA_DO_PIRAI);

    static final DeliveryOnStoreDefinition MERCADINHO = new DeliveryOnStoreDefinition(
        "mercadinho_delivery_valenca",
        "Mercadinho Delivery",
        "Mercadinho Delivery Centro",
        "mercadinho",
        "Praça Balbina Fonseca, 7, A/B - Centro, Valença",
        "Praça Balbina Fonseca, 7, A/B - Centro",
        DeliveryOnFilter.NONE,
        ServedCity.VALENCA);

    static final DeliveryOnStoreDefinition JULINHO = new DeliveryOnStoreDefinition(
        "hortifruti_julinho_valenca",
        "Hortifruti do Julinho",
        "Hortifruti do Julinho Leve Mais Barroso",
        "mercearialevemais",
        "Rua do Barroso, 150 - Barroso, Valença",
        "Rua do Barroso, 150 - Barroso",
        DeliveryOnFilter.NONE,
        ServedCity.VALENCA);

    static final DeliveryOnStoreDefinition BEIRA_RIO = new DeliveryOnStoreDefinition(
        "acougue_beira_rio_barra_do_pirai",
        "Açougue Beira Rio",
        "Açougue Beira Rio Centro",
        "beirario",
        "Avenida Ramiro Jaime da Fonseca, 32 - Centro, Barra do Piraí",
        "Avenida Ramiro Jaime da Fonseca, 32 - Centro",
        DeliveryOnFilter.NONE,
        ServedCity.BARRA_DO_PIRAI);

    static final DeliveryOnStoreDefinition JOIA_DO_NILO = new DeliveryOnStoreDefinition(
        "padaria_joia_do_nilo_valenca",
        "Padaria A Jóia do Nilo",
        "Padaria A Jóia do Nilo Centro",
        "ajoiadonilo",
        "Rua Comendador Araújo Leite, 127, Em Frente ao Fórum - Centro, Valença",
        "Rua Comendador Araújo Leite, 127 - Centro",
        new DeliveryOnFilter(
            Set.of(
                "LANCHES MATINAIS",
                "SALGADOS ASSADOS",
                "SALGADOS FRITOS",
                "BEBIDAS MATINAIS",
                "BOLOS",
                "SUCOS NATURAIS",
                "CONFEITARIA",
                "VITAMINAS"),
            Set.of(
                "cavaca",
                "mini-folhado",
                "mini-pastelzinho",
                "pao-canela",
                "pao-de-batata",
                "pao-de-goiabada",
                "pao-doce",
                "pizza",
                "pudim",
                "sanduiche"),
            true),
        ServedCity.VALENCA);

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

    @Bean
    SupermarketCollector padariaJoiaDoNiloValenca(ObjectMapper mapper, Clock clock) {
        return new DeliveryOnCollector(JOIA_DO_NILO, mapper, clock, Duration.ofSeconds(1));
    }
}
