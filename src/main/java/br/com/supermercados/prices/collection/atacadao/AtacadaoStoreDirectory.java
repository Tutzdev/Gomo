package br.com.supermercados.prices.collection.atacadao;

import java.time.Clock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.supermercados.prices.collection.CollectionCatalogService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "app.collection.enabled", havingValue = "true", matchIfMissing = true)
class AtacadaoStoreDirectory implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AtacadaoStoreDirectory.class);

    private final CollectionCatalogService catalogs;
    private final Clock clock;

    @Override
    public void run(ApplicationArguments arguments) {
        AtacadaoStoreDefinition.STORES.forEach(this::register);
    }

    private void register(AtacadaoStoreDefinition definition) {
        try {
            catalogs.ensureCatalog(definition.directoryMetadata(), definition.store(), clock.instant());
        } catch (RuntimeException exception) {
            LOGGER.warn("Unidade {} não registrada: {}", definition.name(), exception.getMessage());
        }
    }
}
