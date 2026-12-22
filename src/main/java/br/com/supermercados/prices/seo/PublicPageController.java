package br.com.supermercados.prices.seo;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PublicPageController {

    private final SpaShell shell;
    private final DealsPage deals;
    private final ProductPricePage products;
    private final SiteAddress site;

    @GetMapping(value = DealsPage.PATH, produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> deals() {
        if (!shell.available()) {return unavailable();}

        return html(deals.render());
    }

    @GetMapping(value = CityDealsPath.PREFIX + "{city}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> cityDeals(@PathVariable String city) {
        if (!shell.available()) {return unavailable();}

        return html(deals.render(city));
    }

    @GetMapping(value = "/precos/{slug}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> product(@PathVariable String slug) {
        if (!shell.available()) {return unavailable();}

        Optional<UUID> itemId = ProductPagePath.itemIdOf(slug);

        if (itemId.isEmpty()) {return html(ProductPricePage.notFound());}

        PublicPage page = products.render(itemId.get());
        String requested = ProductPagePath.PREFIX + slug;

        if (page.status() == HttpStatus.OK && page.head().path() != null && !page.head().path().equals(requested)) {
            return redirect(page.head().path());
        }

        return html(page);
    }

    private static ResponseEntity<String> unavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    private ResponseEntity<String> html(PublicPage page) {
        return ResponseEntity.status(page.status())
                .cacheControl(CacheControl.noCache())
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                .body(shell.render(page));
    }

    private ResponseEntity<String> redirect(String path) {
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                .location(URI.create(site.absolute(path).orElse(path)))
                .build();
    }
}
