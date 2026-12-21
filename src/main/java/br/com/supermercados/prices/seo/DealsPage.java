package br.com.supermercados.prices.seo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jsoup.nodes.Element;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import br.com.supermercados.prices.common.PageRequests;
import br.com.supermercados.prices.deal.DealResponse;
import br.com.supermercados.prices.deal.DealService;
import br.com.supermercados.prices.deal.DealsResponse;
import br.com.supermercados.prices.price.PriceRange;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class DealsPage {

    static final String PATH = "/ofertas";

    private static final int FIRST_PAGE_SIZE = 24;
    private static final String MAIN_CLASS = "mx-auto w-full max-w-6xl px-4 py-8 sm:px-6 sm:py-12";

    private final DealService deals;
    private final PublicReferenceService referenceData;
    private final SiteAddress site;

    PublicPage render() {
        PublicReferences references = referenceData.load();

        if (!references.hasDefaultCity()) {return withoutDeals(references);}

        DealsResponse firstPage = deals.find(
            null,
            references.defaultCityId(),
            null,
            null,
            null,
            new PriceRange(null, null),
            false,
            PageRequests.create(0, FIRST_PAGE_SIZE, Sort.unsorted()));

        List<DealResponse> listed = firstPage.deals().content();

        return PublicPage.found(
            head(references, listed),
            body(references, listed),
            ServerState.withDeals(references, firstPage));
    }

    private PublicPage withoutDeals(PublicReferences references) {
        return PublicPage.found(
            head(references, List.of()),
            body(references, List.of()),
            null);
    }

    private PageHead head(PublicReferences references, List<DealResponse> listed) {
        String inCity = references.inCity();

        return PageHead.indexed(
            "Ofertas da semana" + inCity + " | Gomo",
            "O que está abaixo do preço de sempre" + inCity + " em cada mercado agora, com o menor preço dos "
                    + "últimos 90 dias. Atualizado até 3 vezes ao dia.",
            PATH,
            listed.isEmpty() ? null : itemList(listed));
    }

    private Map<String, Object> itemList(List<DealResponse> listed) {
        List<Map<String, Object>> items = new ArrayList<>();

        for (int index = 0; index < listed.size(); index++) {
            DealResponse deal = listed.get(index);

            items.add(Map.of(
                "@type", "ListItem",
                "position", index + 1,
                "name", deal.name(),
                "url", productUrl(deal)));
        }

        return Map.of(
            "@context", "https://schema.org",
            "@type", "ItemList",
            "itemListElement", items);
    }

    private String productUrl(DealResponse deal) {
        String path = ProductPagePath.of(deal.itemId(), deal.name());

        return site.absolute(path).orElse(path);
    }

    private static Element body(PublicReferences references, List<DealResponse> listed) {
        Element page = PublicLayout.page(MAIN_CLASS);
        Element main = PublicLayout.main(page);

        PublicLayout.breadcrumb(main, "Ofertas" + references.inCity());

        main.appendElement("h1").addClass("text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl")
                .text("Ofertas da semana" + references.inCity());
        main.appendElement("p").addClass("mt-2 max-w-2xl text-muted").text(
            "Não é o folheto do mercado: é o que está mais barato que o normal agora, comparando com o preço de "
                    + "cada dia do último mês.");

        if (listed.isEmpty()) {
            main.appendElement("p").addClass("mt-6")
                    .text("Nenhuma oferta agora. Os preços são atualizados várias vezes ao dia.");
            return page;
        }

        Element list = main.appendElement("ol").addClass("mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3");

        listed.forEach(deal -> deal(list.appendElement("li").addClass("surface p-4"), deal));

        return page;
    }

    private static void deal(Element card, DealResponse deal) {
        card.appendElement("h2").addClass("font-semibold").appendElement("a")
                .attr("href", ProductPagePath.of(deal.itemId(), deal.name()))
                .text(deal.name());

        card.appendElement("p").addClass("text-sm text-muted").text(deal.storeName());

        Element price = card.appendElement("p").addClass("mt-2 text-xl font-extrabold tabular-nums")
                .text(BrazilianFormat.currency(deal.price()));
        price.appendElement("span").addClass("ml-2 text-sm font-semibold text-success")
                .text("−" + deal.discountPercent() + "%");

        card.appendElement("p").addClass("text-xs text-muted")
                .text("Preço de sempre: " + BrazilianFormat.currency(deal.usualPrice()));
    }
}
