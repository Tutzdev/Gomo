package br.com.supermercados.prices.collection.instadelivery;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.instadelivery.InstaDeliveryCatalog.Group;
import br.com.supermercados.prices.collection.instadelivery.InstaDeliveryCatalog.Item;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.ProductNormalizer;
import tools.jackson.databind.JsonNode;

final class InstaDeliveryProductParser {

    private static final int SOLD_BY_WEIGHT = 2;
    private static final int ANY_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern KILOGRAM_SUFFIX = Pattern.compile("\\s+kg$", ANY_CASE);
    private static final Pattern APPROXIMATE = Pattern.compile("aprox", ANY_CASE);

    private final InstaDeliveryStoreDefinition store;

    InstaDeliveryProductParser(InstaDeliveryStoreDefinition store) {
        this.store = store;
    }

    CollectedProduct parse(Group group, Item item) {
        if (item.id().isBlank() || item.name().isBlank()) {
            throw new IllegalArgumentException("Cadastro incompleto");
        }

        if (!item.visible()) {throw new IllegalArgumentException("Fora da loja online");}

        if (item.hasOptions()) {throw new IllegalArgumentException("Preço depende de opções");}

        BigDecimal price = price(item.price());
        BigDecimal original = original(item.strikePrice(), price);
        boolean onSale = original.compareTo(price) > 0;

        return new CollectedProduct(
            "instadelivery:" + store.slug() + ":product:" + item.id(),
            measuredName(item),
            null,
            null,
            null,
            group.name(),
            onSale ? original : price,
            onSale ? price : null,
            null,
            null,
            null,
            StockAvailability.UNKNOWN,
            secureImage(item.imageUrl()),
            store.website().toString());
    }

    private static String measuredName(Item item) {
        if (APPROXIMATE.matcher(item.name()).find()) {
            throw new IllegalArgumentException("Peso aproximado não confirma a base do preço");
        }

        var kilogram = KILOGRAM_SUFFIX.matcher(item.name());

        if (item.type() == SOLD_BY_WEIGHT && kilogram.find()) {
            return kilogram.replaceFirst("") + " (preço de 1 kg)";
        }

        if (item.type() == SOLD_BY_WEIGHT) {
            throw new IllegalArgumentException("Vendido por peso sem base de preço confirmada");
        }

        if (!ProductNormalizer.statesMeasurement(item.name())) {
            throw new IllegalArgumentException("Sem peso ou medida clara");
        }

        return item.name();
    }

    private static BigDecimal price(JsonNode node) {
        if (!node.isNumber()) {throw new IllegalArgumentException("Preço ausente");}

        BigDecimal price = node.decimalValue().setScale(2, RoundingMode.UNNECESSARY);

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        return price;
    }

    private static BigDecimal original(JsonNode node, BigDecimal price) {
        if (!node.isNumber() || node.decimalValue().signum() <= 0) {return price;}

        return node.decimalValue().setScale(2, RoundingMode.UNNECESSARY);
    }

    private static String secureImage(String url) {
        return url != null && url.startsWith("https://") ? url : null;
    }
}
