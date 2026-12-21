package br.com.supermercados.prices.seo;

import java.net.URI;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SiteAddress {

    private final String base;

    public SiteAddress(@Value("${app.site-url:}") String configured) {
        this.base = normalize(configured);
    }

    public boolean configured() {
        return !base.isEmpty();
    }

    public String base() {
        return base;
    }

    public Optional<String> absolute(String path) {
        return configured() ? Optional.of(base + path) : Optional.empty();
    }

    private static String normalize(String configured) {
        String url = configured == null ? "" : configured.strip().replaceAll("/+$", "");

        if (url.isEmpty()) {return url;}

        URI uri = URI.create(url);

        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null
                || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("app.site-url must be the public HTTP(S) address of the site");
        }

        return url;
    }
}
