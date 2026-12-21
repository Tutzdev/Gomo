package br.com.supermercados.prices.seo;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ProductPagePath {

    static final String PREFIX = "/precos/";

    private static final int MAXIMUM_SLUG_LENGTH = 80;
    private static final Pattern TRAILING_ID = Pattern.compile(
        "([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})$",
        Pattern.CASE_INSENSITIVE);

    private ProductPagePath() {}

    public static String of(UUID itemId, String name) {
        return PREFIX + slug(name) + "-" + itemId;
    }

    static Optional<UUID> itemIdOf(String slug) {
        Matcher matcher = TRAILING_ID.matcher(slug);

        return matcher.find() ? Optional.of(UUID.fromString(matcher.group(1))) : Optional.empty();
    }

    static String slug(String name) {
        String plain = Normalizer.normalize(name == null ? "" : name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (plain.length() > MAXIMUM_SLUG_LENGTH) {
            plain = plain.substring(0, MAXIMUM_SLUG_LENGTH).replaceAll("-+$", "");
        }

        return plain.isEmpty() ? "produto" : plain;
    }
}
