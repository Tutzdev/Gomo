package br.com.supermercados.prices.seo;

import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.supermercados.prices.common.ApiException;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SitemapController {

    private final SitemapService sitemap;
    private final SiteAddress site;

    @GetMapping(value = "/api/v1/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> sitemap() {
        if (!site.configured()) {
            throw new ApiException(
                HttpStatus.NOT_FOUND,
                "Sitemap indisponível: o endereço do site não foi configurado.");
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .body(sitemap.render(site.base()));
    }
}
