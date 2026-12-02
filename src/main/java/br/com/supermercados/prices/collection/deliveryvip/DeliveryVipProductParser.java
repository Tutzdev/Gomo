package br.com.supermercados.prices.collection.deliveryvip;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Category;
import br.com.supermercados.prices.collection.deliveryvip.DeliveryVipPage.Product;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.ProductNormalizer;

final class DeliveryVipProductParser {

    private static final int ANY_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern PRICE = Pattern.compile("R\\$\\s*((?:\\d{1,3}(?:\\.\\d{3})+|\\d+),\\d{2})");

    private static final Pattern MEASUREMENT = Pattern.compile(
        "\\d+(?:[.,]\\d+)?\\s*(?:kg|g|ml|l|litros?)\\b",
        ANY_CASE);

    private static final Pattern APPROXIMATE = Pattern.compile("\\bap{0,2}rox", ANY_CASE);

    private final DeliveryVipStoreDefinition store;

    DeliveryVipProductParser(DeliveryVipStoreDefinition store) {
        this.store = store;
    }

    CollectedProduct parse(Category category, Product product) {
        if (product.id().isBlank() || product.name().isBlank()) {
            throw new IllegalArgumentException("Cadastro incompleto");
        }

        return new CollectedProduct(
            "deliveryvip:" + store.slug() + ":product:" + product.id(),
            measuredName(product),
            null,
            null,
            null,
            category.name(),
            price(product.prices()),
            null,
            null,
            null,
            null,
            StockAvailability.UNKNOWN,
            product.imageUrl(),
            store.website().resolve("/catalog/products/" + product.id()).toString());
    }

    private static String measuredName(Product product) {
        if (APPROXIMATE.matcher(product.name() + " " + product.description()).find()) {
            throw new IllegalArgumentException("Peso aproximado não confirma a base do preço");
        }

        if (ProductNormalizer.statesMeasurement(product.name())) {return product.name();}

        List<String> measurements = MEASUREMENT.matcher(product.description()).results()
                .map(result -> result.group())
                .toList();

        if (measurements.size() != 1) {
            throw new IllegalArgumentException("Sem peso ou medida clara");
        }

        return product.name() + " " + measurements.getFirst();
    }

    private static BigDecimal price(List<String> prices) {
        if (prices.size() != 1) {throw new IllegalArgumentException("Vitrine sem um preço único");}

        var price = PRICE.matcher(prices.getFirst().strip());

        if (!price.matches()) {throw new IllegalArgumentException("Preço variável: " + prices.getFirst().strip());}

        BigDecimal value = new BigDecimal(price.group(1).replace(".", "").replace(',', '.'));

        if (value.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        return value;
    }
}
