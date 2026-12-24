package br.com.supermercados.prices.collection.sistemajj;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.com.supermercados.prices.collection.CollectedProduct;
import br.com.supermercados.prices.collection.sistemajj.SistemaJjFeed.Item;
import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.price.StockAvailability;
import br.com.supermercados.prices.product.Gtin;
import br.com.supermercados.prices.product.ProductNormalizer;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
final class SistemaJjProductParser {

    private static final Pattern PRICE = Pattern.compile("(\\d+\\.\\d{2}) BRL");
    private static final Pattern FINAL_KILOGRAM = Pattern.compile("\\s*KG$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PRICED_BY_KILOGRAM = Pattern.compile("[^\\d\\s]\\s+KG$", Pattern.CASE_INSENSITIVE);

    private static final Pattern SPACED_THOUSAND = Pattern.compile(
        "(?<![\\d.,])(\\d) (000)(?=\\s*(?:ML|GR?)\\b)",
        Pattern.CASE_INSENSITIVE);

    private static final Set<String> FRESH_DEPARTMENTS = Set.of(
        "ACOUGUE",
        "Aves",
        "FRIOS",
        "Frutas Nacionais e Importadas",
        "HORTIFRUTI",
        "Linguiças Frescas e Defumadas");

    private final SistemaJjStoreDefinition store;
    private final Instant collectedAt;

    static boolean needsPublishedUnit(Item item) {
        boolean namedByKilogram = PRICED_BY_KILOGRAM.matcher(item.title()).find();

        return item.gtin().isBlank()
                ? !namedByKilogram && FRESH_DEPARTMENTS.contains(item.department())
                : namedByKilogram;
    }

    static boolean pricedByKilogram(Item item) {
        return item.gtin().isBlank() && PRICED_BY_KILOGRAM.matcher(item.title()).find();
    }

    CollectedProduct parse(Item item, boolean weighed) {
        BigDecimal price = price(item.price());
        Promotion promotion = promotion(item, price);

        return new CollectedProduct(
            "sistemajj:" + store.slug() + ":product:" + required(item.id(), "id"),
            name(item, weighed),
            weighed ? null : gtin(item),
            null,
            null,
            item.department().isBlank() ? null : item.department(),
            price,
            promotion == null ? null : promotion.price(),
            null,
            null,
            promotion == null ? null : promotion.end(),
            availability(item),
            item.image().startsWith("https://") ? item.image() : null,
            required(item.link(), "link"));
    }

    private static String name(Item item, boolean weighed) {
        String title = required(item.title(), "title").replaceAll("\\s+", " ");

        title = SPACED_THOUSAND.matcher(title).replaceAll("$1$2");

        if (!weighed) {
            if (PRICED_BY_KILOGRAM.matcher(title).find()) {
                throw new IllegalArgumentException("Nome por kg em item vendido por unidade");
            }

            return title;
        }

        String base = FINAL_KILOGRAM.matcher(title).replaceFirst("");

        if (base.isBlank() || ProductNormalizer.statesMeasurement(base)) {
            throw new IllegalArgumentException("Item pesado com outra medida no nome");
        }

        return base + " (preço de 1 kg)";
    }

    private Promotion promotion(Item item, BigDecimal regular) {
        if (item.salePrice().isBlank()) {return null;}

        BigDecimal sale = price(item.salePrice());

        if (sale.compareTo(regular) >= 0) {return null;}

        String[] period = item.salePeriod().split("/");

        if (period.length != 2) {throw new IllegalArgumentException("Promoção sem período publicado");}

        Instant start = instant(period[0]);
        Instant end = instant(period[1]);

        return collectedAt.isBefore(start) || collectedAt.isAfter(end) ? null : new Promotion(sale, end);
    }

    private static Instant instant(String published) {
        try {
            return OffsetDateTime.parse(published).toInstant().truncatedTo(ChronoUnit.SECONDS);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Período da promoção fora do formato", exception);
        }
    }

    private static BigDecimal price(String published) {
        Matcher matcher = PRICE.matcher(published);

        if (!matcher.matches()) {throw new IllegalArgumentException("Preço ausente ou fora do formato");}

        BigDecimal price = new BigDecimal(matcher.group(1));

        if (price.signum() <= 0) {throw new IllegalArgumentException("Preço não positivo");}

        return price;
    }

    private static String gtin(Item item) {
        try {
            return Gtin.normalize(item.gtin());
        } catch (ApiException exception) {
            return null;
        }
    }

    private static StockAvailability availability(Item item) {
        return switch (item.availability()) {
            case "in_stock" -> StockAvailability.AVAILABLE;
            case "out_of_stock" -> StockAvailability.UNAVAILABLE;
            default -> StockAvailability.UNKNOWN;
        };
    }

    private static String required(String value, String field) {
        if (value.isBlank()) {throw new IllegalArgumentException("Campo obrigatório ausente: " + field);}

        return value;
    }

    private record Promotion(BigDecimal price, Instant end) {}
}
