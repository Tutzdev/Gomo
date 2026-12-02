package br.com.supermercados.prices.collection.deliveryvip;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class DeliveryVipConfiguration {

    static final DeliveryVipStoreDefinition PADRAO = new DeliveryVipStoreDefinition(
        "acougue_padrao_voldac",
        "Açougue Padrão",
        "Açougue Padrão Voldac",
        URI.create("https://acouguepadrao.dvstore.com.br"),
        "acouguepadrao",
        "Avenida Nossa Senhora do Amparo, 758, 27285-412, Voldac, Volta Redonda, RJ",
        "Avenida Nossa Senhora do Amparo, 758 - Voldac",
        Set.of("KITS"),
        ServedCity.VOLTA_REDONDA);

    @Bean
    SupermarketCollector acouguePadraoVoltaRedonda(Clock clock) {
        return new DeliveryVipCollector(PADRAO, clock, Duration.ofSeconds(1));
    }
}
