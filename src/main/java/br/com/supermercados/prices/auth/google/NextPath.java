package br.com.supermercados.prices.auth.google;

import java.net.URI;
import java.net.URISyntaxException;

final class NextPath {

    static final String DEFAULT = "/app";

    private static final int MAX_LENGTH = 512;

    private NextPath() {}

    static String sanitize(String next) {
        if (next == null || next.length() > MAX_LENGTH) {return DEFAULT;}

        boolean relative = next.startsWith("/") && !next.startsWith("//");

        if (!relative || !next.chars().allMatch(NextPath::isAllowed)) {return DEFAULT;}

        return isPathOnSameSite(next) ? next : DEFAULT;
    }

    private static boolean isAllowed(int character) {
        return character > 0x20 && character < 0x7f && character != '\\';
    }

    private static boolean isPathOnSameSite(String next) {
        try {
            URI uri = new URI(next);

            return uri.getScheme() == null && uri.getRawAuthority() == null;
        } catch (URISyntaxException exception) {
            return false;
        }
    }
}
