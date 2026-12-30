package br.com.supermercados.prices.seo;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SitemapService {

    static final List<String> FIXED_PAGES = List.of(
        "/",
        "/ofertas",
        "/como-funciona",
        "/planos",
        "/duvidas",
        "/termos",
        "/privacidade");
    static final int MAXIMUM_PRODUCT_PAGES = 49_000;

    private final JdbcTemplate jdbc;
    private final PublicReferenceService references;

    SitemapService(JdbcTemplate jdbc, PublicReferenceService references) {
        this.jdbc = jdbc;
        this.references = references;
    }

    @Transactional(readOnly = true)
    public String render(String siteUrl) {
        List<Page> pages = jdbc.query("""
                SELECT id, display_name, updated_at FROM catalog_items
                WHERE active ORDER BY store_count DESC, id LIMIT ?
                """, (row, index) -> new Page(row.getObject("id", UUID.class), row.getString("display_name"),
                row.getTimestamp("updated_at").toInstant()), MAXIMUM_PRODUCT_PAGES);

        List<String> cityPages = references.load().citiesWithPrices().stream()
                .map(city -> CityDealsPath.of(city.name()))
                .toList();

        return render(siteUrl, cityPages, pages);
    }

    static String render(String siteUrl, List<String> cityPages, List<Page> pages) {
        StringBuilder xml = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                """);

        Stream.concat(FIXED_PAGES.stream(), cityPages.stream())
                .forEach(path -> xml.append("  <url><loc>").append(escape(siteUrl + path)).append("</loc></url>\n"));

        for (Page page : pages) {
            xml.append("  <url><loc>").append(escape(siteUrl + ProductPagePath.of(page.id(), page.name())))
                    .append("</loc><lastmod>").append(page.updatedAt().atOffset(ZoneOffset.UTC).toLocalDate())
                    .append("</lastmod></url>\n");
        }

        return xml.append("</urlset>\n").toString();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    record Page(UUID id, String name, Instant updatedAt) {}
}
