package br.com.supermercados.prices.seo;

import java.util.Optional;

import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class HeadTags {

    static final String REPLACED_BY_PAGE = String.join(", ",
        "title",
        "meta[name=description]",
        "meta[name=robots]",
        "meta[property^=og:]",
        "meta[name^=twitter:]",
        "link[rel=canonical]",
        "script[type=application/ld+json]");

    private static final String SITE_NAME = "Gomo";
    private static final String SHARE_IMAGE = "/og-image.png";
    private static final String SHARE_IMAGE_ALT = "Gomo: descubra em qual mercado sua lista sai mais barata";

    private final SiteAddress site;
    private final ScriptJson json;

    void write(Element head, PageHead page) {
        Optional<String> canonical = page.path() == null ? Optional.empty() : site.absolute(page.path());
        Optional<String> image = site.absolute(SHARE_IMAGE);

        head.select(REPLACED_BY_PAGE).remove();

        head.appendElement("title").text(page.title());
        meta(head, "name", "description", page.description());

        if (!page.indexable()) {meta(head, "name", "robots", "noindex");}

        canonical.ifPresent(url -> head.appendElement("link").attr("rel", "canonical").attr("href", url));

        meta(head, "property", "og:type", "website");
        meta(head, "property", "og:site_name", SITE_NAME);
        meta(head, "property", "og:locale", "pt_BR");
        meta(head, "property", "og:title", page.title());
        meta(head, "property", "og:description", page.description());
        canonical.ifPresent(url -> meta(head, "property", "og:url", url));
        image.ifPresent(url -> shareImage(head, url));
        meta(head, "name", "twitter:card", "summary_large_image");
        meta(head, "name", "twitter:title", page.title());
        meta(head, "name", "twitter:description", page.description());
        image.ifPresent(url -> meta(head, "name", "twitter:image", url));

        if (page.jsonLd() != null) {structuredData(head, page.jsonLd());}
    }

    private void structuredData(Element head, Object jsonLd) {
        head.appendElement("script")
                .attr("type", "application/ld+json")
                .attr("data-page-meta", "")
                .appendChild(new DataNode(json.write(jsonLd)));
    }

    private static void shareImage(Element head, String url) {
        meta(head, "property", "og:image", url);
        meta(head, "property", "og:image:width", "1200");
        meta(head, "property", "og:image:height", "630");
        meta(head, "property", "og:image:alt", SHARE_IMAGE_ALT);
    }

    private static void meta(Element head, String attribute, String key, String content) {
        head.appendElement("meta").attr(attribute, key).attr("content", content);
    }
}
