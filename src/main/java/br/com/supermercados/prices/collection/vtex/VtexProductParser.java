package br.com.supermercados.prices.collection.vtex;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.Gtin;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@RequiredArgsConstructor
final class VtexProductParser {

    private static final String STORE_INTERNAL_CODES = "0?02\\d+";

    private final VtexStoreDefinition store;

    CollectedProduct parse(JsonNode product, JsonNode item) {
        JsonNode offer = item.path("sellers").path(0).path("commertialOffer");
        boolean weighed = weighed(item);
        BigDecimal price = price(offer.path("Price"));
        BigDecimal regular = price(offer.path("ListPrice")).max(price);

        return new CollectedProduct(
            store.account() + ":sku:" + required(item, "itemId"),
            name(product, item, weighed),
            weighed ? null : gtin(item),
            product.path("brand").asString(null),
            null,
            department(product),
            regular,
            price.compareTo(regular) < 0 ? price : null,
            null,
            null,
            null,
            availability(offer),
            image(item),
            store.website().resolve(required(product, "link")).toString());
    }

    private static boolean weighed(JsonNode item) {
        String unit = required(item, "measurementUnit");

        if ("kg".equalsIgnoreCase(unit)) {return true;}

        if (!"un".equalsIgnoreCase(unit) || item.path("unitMultiplier").decimalValue().compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException("Unidade sem base de preço confirmada");
        }

        return false;
    }

    private static String name(JsonNode product, JsonNode item, boolean weighed) {
        String field = product.path("items").size() > 1 ? required(item, "nameComplete") : required(product, "productName");
        String name = field.strip().replaceAll("\\s+", " ");

        return weighed ? name + " (preço de 1 kg)" : name;
    }

    private static BigDecimal price(JsonNode node) {
        if (!node.isNumber()) {throw new IllegalArgumentException("Preço ausente");}

        BigDecimal price = node.decimalValue().stripTrailingZeros();

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        if (price.scale() > 2) {throw new IllegalArgumentException("Preço com fração de centavo");}

        return price.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static String gtin(JsonNode item) {
        try {
            String gtin = Gtin.normalize(item.path("ean").asString(null));

            return gtin == null || gtin.matches(STORE_INTERNAL_CODES) ? null : gtin;
        } catch (ApiException exception) {
            return null;
        }
    }

    private static String department(JsonNode product) {
        String[] path = product.path("categories").path(0).asString("").split("/");

        return path.length > 1 ? path[1] : null;
    }

    private static StockAvailability availability(JsonNode offer) {
        return offer.path("AvailableQuantity").asInt(0) > 0
                ? StockAvailability.AVAILABLE
                : StockAvailability.UNAVAILABLE;
    }

    private static String image(JsonNode item) {
        String image = item.path("images").path(0).path("imageUrl").asString("");

        return image.startsWith("https://") ? image : null;
    }

    private static String required(JsonNode node, String field) {
        String value = node.path(field).asString("");

        if (value.isBlank()) {throw new IllegalArgumentException("Campo obrigatório ausente: " + field);}

        return value;
    }
}
