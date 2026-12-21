package br.com.supermercados.prices.seo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jsoup.nodes.Element;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import br.com.supermercados.prices.catalog.CatalogItemDetailResponse;
import br.com.supermercados.prices.catalog.CatalogItemDetailResponse.StoreOffer;
import br.com.supermercados.prices.catalog.CatalogItemResponse;
import br.com.supermercados.prices.catalog.CatalogService;
import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.subscription.ComparisonAccess;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class ProductPricePage {

    private static final String MAIN_CLASS = "mx-auto w-full max-w-4xl px-4 py-8 sm:px-6 sm:py-12";
    private static final String SITE_NAME = "Gomo";

    private final CatalogService catalog;
    private final PublicReferenceService referenceData;
    private final SiteAddress site;

    PublicPage render(UUID itemId) {
        PublicReferences references = referenceData.load();
        CatalogItemDetailResponse detail;

        try {
            detail = catalog.find(itemId, references.defaultCityId(), null, ComparisonAccess.of(null));
        } catch (ApiException exception) {
            if (exception.getStatus() != HttpStatus.NOT_FOUND) {throw exception;}

            return notFound();
        }

        String path = ProductPagePath.of(detail.item().id(), detail.item().name());

        return PublicPage.found(
            head(detail, references, path),
            body(detail, references),
            ServerState.withCatalogItem(references, itemId, detail));
    }

    static PublicPage notFound() {
        Element page = PublicLayout.page(MAIN_CLASS);
        Element main = PublicLayout.main(page);

        main.appendElement("h1").addClass("text-2xl font-extrabold").text("Produto não encontrado");
        main.appendElement("p").text("Este produto saiu do catálogo ou o endereço está incompleto.");
        main.appendElement("a").attr("href", "/").text("Ir para o início");

        return PublicPage.notFound(
            PageHead.hidden("Produto não encontrado | " + SITE_NAME, "Este produto saiu do catálogo do Gomo."),
            page);
    }

    private PageHead head(CatalogItemDetailResponse detail, PublicReferences references, String path) {
        CatalogItemResponse item = detail.item();
        String title = item.name() + ": preço" + references.inCity() + " | " + SITE_NAME;
        String description = description(detail, references);

        if (detail.offers().isEmpty()) {return PageHead.hidden(title, description);}

        return PageHead.indexed(title, description, path, structuredData(item, path));
    }

    private static String description(CatalogItemDetailResponse detail, PublicReferences references) {
        CatalogItemResponse item = detail.item();

        if (item.lowestPrice() == null) {
            return "Compare o preço de " + item.name() + " nos mercados" + references.inCity()
                    + ", atualizado várias vezes por dia.";
        }

        int pricedStores = pricedStores(detail);
        String store = item.lowestPriceStore() == null ? "" : " no " + item.lowestPriceStore();

        return item.name() + ": a partir de " + BrazilianFormat.currency(item.lowestPrice()) + store + ". "
                + "Compare o preço em " + pricedStores + (pricedStores == 1 ? " mercado" : " mercados")
                + references.inCity() + ", atualizado várias vezes por dia.";
    }

    private Map<String, Object> structuredData(CatalogItemResponse item, String path) {
        String url = site.absolute(path).orElse(path);
        Map<String, Object> product = new LinkedHashMap<>();

        product.put("@type", "Product");
        product.put("@id", url + "#produto");
        product.put("name", item.name());
        product.put("url", url);

        if (item.imageUrl() != null) {product.put("image", List.of(item.imageUrl()));}

        if (item.brand() != null) {product.put("brand", Map.of("@type", "Brand", "name", item.brand()));}

        if (item.category() != null) {product.put("category", item.category());}

        if (item.lowestPrice() != null && item.highestPrice() != null) {product.put("offers", offers(item));}

        return Map.of(
            "@context", "https://schema.org",
            "@graph", List.of(product, breadcrumb(item.name(), url)));
    }

    private static Map<String, Object> offers(CatalogItemResponse item) {
        return Map.of(
            "@type", "AggregateOffer",
            "priceCurrency", "BRL",
            "lowPrice", item.lowestPrice(),
            "highPrice", item.highestPrice(),
            "offerCount", item.pricedStores());
    }

    private Map<String, Object> breadcrumb(String name, String url) {
        List<Map<String, Object>> trail = new ArrayList<>();

        trail.add(crumb(1, SITE_NAME, site.absolute("/").orElse("/")));
        trail.add(crumb(2, name, url));

        return Map.of("@type", "BreadcrumbList", "itemListElement", trail);
    }

    private static Map<String, Object> crumb(int position, String name, String url) {
        return Map.of(
            "@type", "ListItem",
            "position", position,
            "name", name,
            "item", url);
    }

    private static Element body(CatalogItemDetailResponse detail, PublicReferences references) {
        Element page = PublicLayout.page(MAIN_CLASS);
        Element main = PublicLayout.main(page);

        PublicLayout.breadcrumb(main, "Preços" + references.inCity());

        Element article = main.appendElement("article").addClass("surface overflow-hidden");
        summary(article.appendElement("header").addClass("p-5 sm:p-6"), detail, references);
        offerList(article, detail.offers());
        lockedStores(article, detail.access());

        main.appendElement("p").addClass("mt-3 text-xs text-muted").text(
            "Preços publicados pelos próprios mercados nos seus sites e atualizados várias vezes por dia. "
                    + "Confira no mercado antes de comprar.");

        Element invite = main.appendElement("section").addClass("surface mt-8 p-5 sm:p-6");
        invite.appendElement("h2").addClass("text-lg font-extrabold")
                .text("Monte sua lista e veja onde a compra inteira sai mais barata");
        invite.appendElement("p").addClass("mt-1 text-sm text-muted")
                .text("O Gomo soma os preços da sua lista em cada mercado" + references.inCity()
                        + " e mostra a diferença. É grátis.");
        invite.appendElement("a").attr("href", "/entrar?modo=cadastro").text("Criar conta grátis");

        return page;
    }

    private static void summary(Element header, CatalogItemDetailResponse detail, PublicReferences references) {
        CatalogItemResponse item = detail.item();
        String details = Stream.of(item.brand(), item.sizeLabel(), item.category())
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" · "));

        header.appendElement("h1").addClass("text-2xl font-extrabold leading-tight tracking-tight sm:text-3xl")
                .text(item.name());

        if (!details.isEmpty()) {header.appendElement("p").addClass("mt-1 text-sm text-muted").text(details);}

        if (item.lowestPrice() != null) {
            Element lowest = header.appendElement("p").addClass("mt-3 text-base").appendText("A partir de ");
            lowest.appendElement("strong").addClass("text-xl font-extrabold text-success")
                    .text(BrazilianFormat.currency(item.lowestPrice()));

            if (item.lowestPriceStore() != null) {lowest.appendText(" no " + item.lowestPriceStore());}
        }

        Element status = header.appendElement("p").addClass("mt-2 text-sm text-muted")
                .text(storeCount(pricedStores(detail)) + references.inCity());

        if (item.pricesCollectedAt() != null) {
            status.appendText(" · Atualizado em " + BrazilianFormat.dateTime(item.pricesCollectedAt()));
        }
    }

    private static void offerList(Element article, List<StoreOffer> offers) {
        if (offers.isEmpty()) {
            article.appendElement("p").addClass("p-5")
                    .text("Nenhum mercado com preço atual agora. Os preços são atualizados várias vezes ao dia.");
            return;
        }

        Element list = article.appendElement("ol").addClass("divide-y divide-border");
        BigDecimal cheapest = offers.getFirst().price().unitPrice();

        for (int index = 0; index < offers.size(); index++) {
            offer(list.appendElement("li").addClass("px-5 py-4 sm:px-6"), offers.get(index), index, cheapest);
        }
    }

    private static void offer(Element row, StoreOffer offer, int index, BigDecimal cheapest) {
        BigDecimal price = offer.price().unitPrice();
        Element store = row.appendElement("h2").addClass("font-semibold").text(offer.storeName());

        if (index == 0) {store.appendElement("span").addClass("sr-only").text(" (mais barato)");}

        Element value = row.appendElement("p").addClass("text-xl font-extrabold tabular-nums")
                .text(BrazilianFormat.currency(price));

        if (offer.price().promotionApplied()) {value.appendElement("span").addClass("text-xs").text(" Promoção");}

        if (index > 0) {
            row.appendElement("p").addClass("text-xs text-muted")
                    .text("+" + BrazilianFormat.currency(price.subtract(cheapest)));
        }

        if (offer.price().observation() != null) {
            row.appendElement("p").addClass("text-xs text-muted")
                    .text("Visto em " + BrazilianFormat.dateTime(offer.price().observation().collectedAt()));
        }
    }

    private static void lockedStores(Element article, ComparisonAccess access) {
        int locked = access.lockedStores();

        if (locked <= 0) {return;}

        article.appendElement("p").addClass("border-t border-border px-5 py-3 text-sm text-muted").text(locked == 1
                ? "Mais 1 mercado tem preço deste produto. Veja todos dentro do Gomo."
                : "Mais " + locked + " mercados têm preço deste produto. Veja todos dentro do Gomo.");
    }

    private static int pricedStores(CatalogItemDetailResponse detail) {
        return detail.offers().size() + detail.access().lockedStores();
    }

    private static String storeCount(int pricedStores) {
        if (pricedStores == 1) {return "Preço atual em 1 mercado";}

        return pricedStores > 1 ? "Preço atual em " + pricedStores + " mercados" : "Sem preço atual nos mercados";
    }
}
