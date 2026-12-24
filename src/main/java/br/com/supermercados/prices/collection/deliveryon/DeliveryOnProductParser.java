package br.com.supermercados.prices.collection.deliveryon;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.deliveryon.DeliveryOnPage.Listing;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.ProductNormalizer;

final class DeliveryOnProductParser {

    private static final int ANY_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    private static final Pattern LISTING = Pattern.compile("(.+?)\\s+—\\s+(\\d+\\.\\d{2})");
    private static final Pattern APPROXIMATE = Pattern.compile("aprox", ANY_CASE);
    private static final Pattern PER_KILOGRAM = Pattern.compile("[\\s\\-–/]*\\bkg\\b", ANY_CASE);

    private static final Pattern DESCRIBED_SIZE = Pattern.compile(
        "(\\d+(?:[.,]\\d+)?)\\s*(kg|gramas|g|ml|litros?|l)\\b",
        ANY_CASE);

    private static final Pattern APPROXIMATE_SIZE = Pattern.compile(
        "aprox[^\\d\\n]{0,20}\\d+(?:[.,]\\d+)?(?:\\s*a\\s*\\d+(?:[.,]\\d+)?)?\\s*(?:kg|gramas|g|ml|litros?|l)\\b",
        ANY_CASE);

    private static final Pattern UNIT_COUNT = Pattern.compile(
        "\\b(?:un|unidades?)\\b",
        ANY_CASE);

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");

    private final DeliveryOnStoreDefinition store;

    DeliveryOnProductParser(DeliveryOnStoreDefinition store) {
        this.store = store;
    }

    static String listedName(Listing listing) {
        Matcher matcher = LISTING.matcher(listing.text().strip());

        return matcher.matches() ? matcher.group(1).strip() : listing.text().strip();
    }

    CollectedProduct parse(String category, Listing listing) {
        Matcher matcher = LISTING.matcher(listing.text().strip());

        if (!matcher.matches()) {throw new IllegalArgumentException("Nome e preço fora do formato da loja");}

        String listedName = matcher.group(1).strip();
        BigDecimal price = new BigDecimal(matcher.group(2));

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        String key = key(listedName);

        if (store.filter().excludesProduct(key)) {
            throw new IllegalArgumentException("Item de preparo da loja fora da comparação");
        }

        String name = name(listedName, listing.description());

        if (store.filter().requiresUnit() && !statesUnit(name)) {
            throw new IllegalArgumentException("Item sem medida nem quantidade");
        }

        return new CollectedProduct(
            "deliveryon:" + store.slug() + ":product:" + key,
            name,
            null,
            null,
            listing.description().isBlank() ? null : listing.description(),
            category,
            price,
            null,
            null,
            null,
            null,
            StockAvailability.UNKNOWN,
            null,
            store.website().toString());
    }

    private static String name(String listedName, String description) {
        if (APPROXIMATE.matcher(listedName).find()) {
            throw new IllegalArgumentException("Peso aproximado não confirma a base do preço");
        }

        if (ProductNormalizer.statesMeasurement(listedName)) {return listedName;}

        Matcher perKilogram = PER_KILOGRAM.matcher(listedName);

        if (perKilogram.find()) {
            String base = perKilogram.replaceAll("").strip();

            if (base.isBlank()) {throw new IllegalArgumentException("Nome sem produto");}

            return base + " (preço de 1 kg)";
        }

        if (APPROXIMATE_SIZE.matcher(description).find()) {
            throw new IllegalArgumentException("Peso aproximado não confirma a base do preço");
        }

        Set<String> sizes = DESCRIBED_SIZE.matcher(description).results()
                .map(size -> size.group(1) + unit(size.group(2)))
                .collect(Collectors.toSet());

        return sizes.size() == 1 ? listedName + " " + sizes.iterator().next() : listedName;
    }

    private static boolean statesUnit(String name) {
        return ProductNormalizer.statesMeasurement(name) || UNIT_COUNT.matcher(name).find();
    }

    private static String unit(String described) {
        String unit = described.toLowerCase(Locale.ROOT);

        if (unit.startsWith("grama")) {return "g";}

        if (unit.startsWith("litro")) {return "l";}

        return unit;
    }

    static String key(String listedName) {
        String plain = Normalizer.normalize(listedName, Normalizer.Form.NFD);
        String lower = DIACRITICS.matcher(plain).replaceAll("").toLowerCase(Locale.ROOT);

        return NON_ALPHANUMERIC.matcher(lower).replaceAll("-").replaceAll("^-+|-+$", "");
    }
}
