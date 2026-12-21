package br.com.supermercados.prices.seo;

import org.jsoup.nodes.Element;
import org.springframework.http.HttpStatus;

record PublicPage(HttpStatus status, PageHead head, Element body, ServerState state) {

    static PublicPage found(PageHead head, Element body, ServerState state) {
        return new PublicPage(HttpStatus.OK, head, body, state);
    }

    static PublicPage notFound(PageHead head, Element body) {
        return new PublicPage(HttpStatus.NOT_FOUND, head, body, null);
    }
}
