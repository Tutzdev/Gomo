package br.com.supermercados.prices.collection.atacadao;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.SupermarketCollector;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class AtacadaoConfiguration {

    @Bean
    SupermarketCollector atacadaoVoltaRedonda(ObjectMapper mapper, Clock clock) {
        return new AtacadaoCollector(AtacadaoStoreDefinition.SAO_GERALDO, mapper, clock);
    }

    @Bean
    SupermarketCollector atacadaoResende(ObjectMapper mapper, Clock clock) {
        return new AtacadaoCollector(AtacadaoStoreDefinition.RESENDE, mapper, clock);
    }

    @Bean
    @ConditionalOnProperty(name = "app.collection.atacadao-benfica.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector atacadaoRioDeJaneiro(ObjectMapper mapper, Clock clock) {
        return new AtacadaoCollector(AtacadaoStoreDefinition.BENFICA, mapper, clock);
    }
}
