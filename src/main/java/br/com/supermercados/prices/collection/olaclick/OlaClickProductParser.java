package br.com.supermercados.prices.collection.olaclick;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.olaclick.OlaClickPage.Category;
import br.com.supermercados.prices.collection.olaclick.OlaClickPage.Product;
import br.com.supermercados.prices.collection.olaclick.OlaClickPage.Variant;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.ProductNormalizer;
import tools.jackson.databind.JsonNode;

final class OlaClickProductParser {

    private static final int ANY_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    private static final Pattern SOLD_BY_WEIGHT = Pattern.compile(
        "pesar|pesagem|pesamos|é pesad[ao]|diferença (?:de peso|em gramas)|por quilo",
        ANY_CASE);

    private static final Pattern ONE_KILOGRAM = Pattern.compile("1\\s*kg", ANY_CASE);
    private static final Pattern APPROXIMATE = Pattern.compile("aprox", ANY_CASE);
    private static final Pattern MADE_TO_ORDER = Pattern.compile("encomenda", ANY_CASE);

    private final OlaClickStoreDefinition store;

    OlaClickProductParser(OlaClickStoreDefinition store) {
        this.store = store;
    }

    Result parse(Category category, Product product) {
        Optional<String> rejection = rejection(product);

        if (rejection.isPresent()) {
            return new Result(List.of(), List.of(warning(product.name(), rejection.get())));
        }

        boolean soldByWeight = SOLD_BY_WEIGHT.matcher(product.description()).find();

        Optional<Variant> kilogram = product.variants().stream()
                .filter(variant -> soldByWeight && ONE_KILOGRAM.matcher(variant.name()).matches())
                .findFirst();

        List<Variant> variants = kilogram.map(List::of).orElse(product.variants());
        List<CollectedProduct> products = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (Variant variant : variants) {
            try {
                String name = kilogram.isPresent()
                        ? product.name() + " (preço de 1 kg)"
                        : packageName(product, variant, soldByWeight);

                products.add(collected(category, product, variant, name));
            } catch (IllegalArgumentException | ArithmeticException exception) {
                warnings.add(warning(product.name() + " " + variant.name(), exception.getMessage()));
            }
        }

        return new Result(products, warnings);
    }

    private static Optional<String> rejection(Product product) {
        if (product.name().isBlank() || product.slug().isBlank()) {return Optional.of("Cadastro incompleto");}

        if (!product.visible()) {return Optional.of("Fora da loja online");}

        if (MADE_TO_ORDER.matcher(product.name()).find()) {return Optional.of("Vendido só por encomenda");}

        if (product.variants().isEmpty()) {return Optional.of("Sem variação com preço");}

        return Optional.empty();
    }

    private static String packageName(Product product, Variant variant, boolean soldByWeight) {
        if (APPROXIMATE.matcher(variant.name()).find()) {
            throw new IllegalArgumentException("Peso aproximado não confirma a base do preço");
        }

        boolean measuredName = ProductNormalizer.statesMeasurement(product.name());
        boolean measuredVariant = ProductNormalizer.statesMeasurement(variant.name());

        if (measuredName && measuredVariant) {
            throw new IllegalArgumentException("Nome e variação informam medida");
        }

        if ((soldByWeight || product.hasOptions()) && !measuredName && !measuredVariant) {
            throw new IllegalArgumentException("Vendido por peso sem base de preço confirmada");
        }

        return variant.name().isBlank() ? product.name() : product.name() + " " + variant.name();
    }

    private CollectedProduct collected(
        Category category,
        Product product,
        Variant variant,
        String name) {

        if (variant.id().isBlank()) {throw new IllegalArgumentException("Variação sem identidade");}

        BigDecimal price = price(variant.price());
        BigDecimal original = variant.originalPrice().isNumber() ? price(variant.originalPrice()) : price;
        boolean onSale = original.compareTo(price) > 0;

        return new CollectedProduct(
            "olaclick:" + store.slug() + ":product:" + variant.id(),
            name,
            null,
            null,
            null,
            category.name(),
            onSale ? original : price,
            onSale ? price : null,
            null,
            null,
            null,
            availability(product, variant),
            secureImage(product.imageUrl()),
            store.website().resolve("/" + category.slug() + "/" + product.slug()).toString());
    }

    private static BigDecimal price(JsonNode node) {
        if (!node.isNumber()) {throw new IllegalArgumentException("Preço ausente");}

        BigDecimal price = node.decimalValue().setScale(2, RoundingMode.UNNECESSARY);

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        return price;
    }

    private static StockAvailability availability(Product product, Variant variant) {
        if (!product.stockEnabled() || !variant.stock().isNumber()) {return StockAvailability.UNKNOWN;}

        return variant.stock().decimalValue().signum() > 0
                ? StockAvailability.AVAILABLE
                : StockAvailability.UNAVAILABLE;
    }

    private static String secureImage(String url) {
        return url != null && url.startsWith("https://") ? url : null;
    }

    private static String warning(String name, String reason) {
        return "Produto " + name.strip() + ": " + reason;
    }

    record Result(List<CollectedProduct> products, List<String> warnings) {}
}
