package br.com.supermercados.prices.collection.instabuy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.format.DateTimeParseException;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.price.StockAvailability;
import tools.jackson.databind.JsonNode;

final class InstabuyProductParser {

    private static final String KILOGRAM = "KG";
    private static final String IMAGES = "https://assets.ibecom.com.br/ib.item.image.medium/m-";

    private final InstabuyStoreDefinition store;
    private final Instant now;

    InstabuyProductParser(InstabuyStoreDefinition store, Instant now) {
        this.store = store;
        this.now = now;
    }

    CollectedProduct parse(JsonNode product, String category) {
        String id = product.path("id").asString("");
        String name = product.path("name").asString("").strip();

        if (id.isBlank() || name.isBlank()) {throw new IllegalArgumentException("Cadastro incompleto");}

        JsonNode prices = product.path("price_config");
        BigDecimal regular = price(prices.path("price"));
        JsonNode discount = prices.path("price_discount");
        Instant promotionEnd = promotionEnd(discount);
        BigDecimal promotional = promotional(discount, regular, promotionEnd);

        return new CollectedProduct(
            "instabuy:" + store.slug() + ":product:" + id,
            measuredName(product, name),
            null,
            blankToNull(product.path("brand").asString("")),
            null,
            category,
            regular,
            promotional,
            null,
            null,
            promotional == null ? null : promotionEnd,
            availability(product.path("stock")),
            image(product.path("image").asString("")),
            store.website().resolve("/p/" + product.path("slug").asString(id)).toString());
    }

    private static String measuredName(JsonNode product, String name) {
        if (!KILOGRAM.equals(product.path("unit_type").asString(""))) {return name;}

        return name + " (preço de 1 kg)";
    }

    private static BigDecimal price(JsonNode node) {
        if (!node.isNumber()) {throw new IllegalArgumentException("Preço ausente");}

        BigDecimal price = node.decimalValue().setScale(2, RoundingMode.HALF_UP);

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        return price;
    }

    private BigDecimal promotional(JsonNode discount, BigDecimal regular, Instant end) {
        if (!discount.path("promo_price").isNumber()) {return null;}

        if (end != null && !end.isAfter(now)) {return null;}

        BigDecimal promotional = price(discount.path("promo_price"));

        return promotional.compareTo(regular) < 0 ? promotional : null;
    }

    private static Instant promotionEnd(JsonNode discount) {
        String end = discount.path("end_date").asString("");

        if (end.isBlank()) {return null;}

        try {
            return Instant.parse(end);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private static StockAvailability availability(JsonNode stock) {
        if (!stock.path("has_available_stock").isBoolean()) {return StockAvailability.UNKNOWN;}

        return stock.path("has_available_stock").asBoolean()
                ? StockAvailability.AVAILABLE
                : StockAvailability.UNAVAILABLE;
    }

    private static String image(String file) {
        return file.isBlank() ? null : IMAGES + file;
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value.strip();
    }
}
