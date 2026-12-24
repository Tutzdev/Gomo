package br.com.supermercados.prices.collection;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.SqlArrayValue;
import org.springframework.stereotype.Component;

import br.com.supermercados.prices.basicitem.BasicItems;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.ProductNormalizer;
import br.com.supermercados.prices.product.ProductNormalizer.NormalizedProduct;
import br.com.supermercados.prices.product.ProductObservation;

@Component
public class NeverStockedOffers {

    private static final String REFERENCES_WORTH_KEEPING = """
            SELECT reference.source_reference
            FROM product_source_references reference
            WHERE reference.source_id = ?
              AND reference.source_reference = ANY (?)
              AND (EXISTS (SELECT 1 FROM daily_lowest_prices daily
                           WHERE daily.product_id = reference.product_id AND daily.store_id = ?)
                   OR EXISTS (SELECT 1 FROM basic_item_products basic
                              WHERE basic.product_id = reference.product_id))
            """;

    private final JdbcTemplate jdbc;
    private final Set<String> sourceCodes;

    public NeverStockedOffers(
        JdbcTemplate jdbc,
        @Value("${app.collection.skip-never-stocked-sources:}") Set<String> sourceCodes) {

        this.jdbc = jdbc;
        this.sourceCodes = Set.copyOf(sourceCodes);
    }

    public boolean skippedFor(CollectorMetadata metadata) {
        return sourceCodes.contains(metadata.sourceCode());
    }

    public Set<String> references(
        CollectorMetadata metadata,
        CollectionCatalog catalog,
        List<CollectedProduct> products) {

        if (!skippedFor(metadata)) {return Set.of();}

        List<CollectedProduct> outOfStock = products.stream()
                .filter(product -> product.availability() == StockAvailability.UNAVAILABLE)
                .toList();

        if (outOfStock.isEmpty()) {return Set.of();}

        Set<String> worthKeeping = referencesWorthKeeping(catalog, outOfStock);

        return outOfStock.stream()
                .filter(product -> !worthKeeping.contains(product.sourceReference()))
                .filter(product -> !isBasicItem(product))
                .map(CollectedProduct::sourceReference)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean isBasicItem(CollectedProduct product) {
        NormalizedProduct normalized = ProductNormalizer.normalize(new ProductObservation(
            product.gtin(),
            product.name(),
            product.brand(),
            product.description(),
            null,
            null,
            product.category(),
            null));

        return BasicItems.matchPackage(
            product.name().strip(),
            normalized.packageDescription(),
            normalized.quantity(),
            normalized.unit()).isPresent();
    }

    private Set<String> referencesWorthKeeping(CollectionCatalog catalog, List<CollectedProduct> outOfStock) {
        String[] references = outOfStock.stream().map(CollectedProduct::sourceReference).toArray(String[]::new);

        return new HashSet<>(jdbc.queryForList(
            REFERENCES_WORTH_KEEPING,
            String.class,
            catalog.sourceId(),
            new SqlArrayValue("varchar", references),
            catalog.storeId()));
    }
}
