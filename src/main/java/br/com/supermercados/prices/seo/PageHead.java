package br.com.supermercados.prices.seo;

public record PageHead(
        String title,
        String description,
        String path,
        boolean indexable,
        Object jsonLd) {

    public static PageHead indexed(String title, String description, String path, Object jsonLd) {
        return new PageHead(
            title,
            description,
            path,
            true,
            jsonLd);
    }

    public static PageHead hidden(String title, String description) {
        return new PageHead(
            title,
            description,
            null,
            false,
            null);
    }
}
