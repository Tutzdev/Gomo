package br.com.supermercados.prices.collection.mercafacil;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.supermercados.prices.collection.ServedCity;
import br.com.supermercados.prices.collection.SupermarketCollector;
import tools.jackson.databind.ObjectMapper;

@Configuration
@ConditionalOnProperty(name = "app.collection.regional.enabled", havingValue = "true", matchIfMissing = true)
public class MercafacilConfiguration {

    static final MercafacilStoreDefinition PAME = new MercafacilStoreDefinition(
        "pame_santo_agostinho",
        "Pame",
        "Pame Santo Agostinho",
        URI.create("https://www.pamesupermercados.com.br"),
        "loja-01",
        "6647c2d35aa7f3f538ab875b",
        "26185052000173",
        "Rua Mil e Cinquenta e Seis, 9 - Santo Agostinho - Volta Redonda/RJ",
        ServedCity.VOLTA_REDONDA);

    static final MercafacilStoreDefinition VILLE = new MercafacilStoreDefinition(
        "ville_sessenta",
        "Ville",
        "Ville Sessenta",
        URI.create("https://www.villesupermercado.com.br"),
        "loja",
        "655662fde8f60d001eedf70c",
        "32877857000180",
        "Rua Trinta e Cinco, 48 - Sessenta - Volta Redonda/RJ",
        ServedCity.VOLTA_REDONDA);

    static final MercafacilStoreDefinition ESTRELA = new MercafacilStoreDefinition(
        "estrela_quatis",
        "Estrela",
        "Estrela Supermercados Centro",
        URI.create("https://www.estrelaquatis.com.br"),
        "loja",
        "1",
        "10734089000173",
        "Rua Faustino Pinheiro, 140 - Centro - Quatis/RJ",
        ServedCity.QUATIS);

    static final MercafacilStoreDefinition PRINCESA = new MercafacilStoreDefinition(
        "princesa_copacabana",
        "Princesa",
        "Princesa Copacabana",
        URI.create("https://www.princesasupermercados.com.br"),
        "copacabana",
        "65314468187de6b89070cf81",
        "27833615000406",
        "Rua Bolívar, 34 - Copacabana - Rio de Janeiro/RJ",
        ServedCity.RIO_DE_JANEIRO);

    @Bean
    SupermarketCollector pameVoltaRedonda(ObjectMapper mapper, Clock clock) {
        return new MercafacilCollector(PAME, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    SupermarketCollector villeVoltaRedonda(ObjectMapper mapper, Clock clock) {
        return new MercafacilCollector(VILLE, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    SupermarketCollector estrelaQuatis(ObjectMapper mapper, Clock clock) {
        return new MercafacilCollector(ESTRELA, mapper, clock, Duration.ofSeconds(1));
    }

    @Bean
    @ConditionalOnProperty(name = "app.collection.princesa.enabled", havingValue = "true", matchIfMissing = true)
    SupermarketCollector princesaRioDeJaneiro(ObjectMapper mapper, Clock clock) {
        return new MercafacilCollector(PRINCESA, mapper, clock, Duration.ofSeconds(1));
    }
}
