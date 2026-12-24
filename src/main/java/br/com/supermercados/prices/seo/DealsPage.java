package br.com.supermercados.prices.seo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jsoup.nodes.Element;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import br.com.supermercados.prices.common.PageRequests;
import br.com.supermercados.prices.deal.DealResponse;
import br.com.supermercados.prices.deal.DealService;
import br.com.supermercados.prices.deal.DealsResponse;
import br.com.supermercados.prices.location.CityResponse;
import br.com.supermercados.prices.price.PriceRange;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class DealsPage {

    static final String PATH = "/ofertas";

    private static final int FIRST_PAGE_SIZE = 24;
    private static final String MAIN_CLASS = "mx-auto w-full max-w-6xl px-4 py-8 sm:px-6 sm:py-12";

    private static final String DELIVERY_FEE_NOTE = "Confira a taxa e o pedido mínimo da entrega no site da loja.";

    private final DealService deals;
    private final PublicReferenceService referenceData;
    private final SiteAddress site;

    PublicPage render() {
        PublicReferences references = referenceData.load();

        if (!references.hasDefaultCity()) {return page(references, "", hubHead(List.of()), List.of(), null);}

        DealsResponse firstPage = firstPage(references);
        List<DealResponse> listed = firstPage.deals().content();

        return page(references, "", hubHead(listed), listed, firstPage);
    }

    PublicPage render(String citySlug) {
        PublicReferences references = referenceData.load();
        String path = CityDealsPath.PREFIX + citySlug;
        Optional<CityResponse> city = references.cityAt(path);

        if (city.isEmpty()) {return notFound(references);}

        PublicReferences inCity = references.in(city.get());
        DealsResponse firstPage = firstPage(inCity);
        List<DealResponse> listed = firstPage.deals().content();

        return page(inCity, inCity.inCity(), cityHead(inCity, path, listed), listed, firstPage);
    }

    private DealsResponse firstPage(PublicReferences references) {
        return deals.find(
            null,
            references.defaultCityId(),
            null,
            null,
            null,
            new PriceRange(null, null),
            false,
            PageRequests.create(0, FIRST_PAGE_SIZE, Sort.unsorted()));
    }

    private static PublicPage page(
        PublicReferences references,
        String inCity,
        PageHead head,
        List<DealResponse> listed,
        DealsResponse firstPage) {

        return PublicPage.found(
            head,
            body(references, inCity, listed),
            firstPage == null ? null : ServerState.withDeals(references, firstPage));
    }

    private static PublicPage notFound(PublicReferences references) {
        Element page = PublicLayout.page(MAIN_CLASS);
        Element main = PublicLayout.main(page);

        main.appendElement("h1").addClass("text-3xl font-extrabold").text("Cidade não encontrada");
        main.appendElement("p").addClass("mt-2 text-muted").text("O Gomo ainda não compara preços nesta cidade.");
        cityLinks(main, references);

        return PublicPage.notFound(
            PageHead.hidden("Cidade não encontrada | Gomo", "O Gomo ainda não compara preços nesta cidade."),
            page);
    }

    private PageHead hubHead(List<DealResponse> listed) {
        return PageHead.indexed(
            "Ofertas de supermercado da semana | Gomo",
            "O que está abaixo do preço de sempre em cada mercado da sua cidade agora, com o menor preço dos "
                    + "últimos 90 dias. Atualizado até 3 vezes ao dia.",
            PATH,
            listed.isEmpty() ? null : itemList(listed));
    }

    private PageHead cityHead(PublicReferences references, String path, List<DealResponse> listed) {
        String inCity = references.inCity();
        String title = "Ofertas de supermercado" + inCity + " hoje | Gomo";
        String where = references.servedOnlyByDelivery() ? " nos mercados que entregam" + inCity
                : inCity + " em cada mercado";
        String description = "O que está abaixo do preço de sempre" + where + " agora, com o menor "
                + "preço dos últimos 90 dias. Atualizado até 3 vezes ao dia.";

        if (references.comparedStores().isEmpty()) {return PageHead.hidden(title, description);}

        return PageHead.indexed(
            title,
            description,
            path,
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

    private static Element body(PublicReferences references, String inCity, List<DealResponse> listed) {
        Element page = PublicLayout.page(MAIN_CLASS);
        Element main = PublicLayout.main(page);

        PublicLayout.breadcrumb(main, "Ofertas" + inCity);

        main.appendElement("h1").addClass("text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl")
                .text("Ofertas da semana" + inCity);
        main.appendElement("p").addClass("mt-2 max-w-2xl text-muted").text(
            "Não é o folheto do mercado: é o que está mais barato que o normal agora, comparando com o preço de "
                    + "cada dia do último mês.");

        if (!inCity.isEmpty()) {pricedStores(main, references);}

        cityLinks(main, references);

        if (listed.isEmpty()) {
            main.appendElement("p").addClass("mt-6")
                    .text("Nenhuma oferta agora. Os preços são atualizados várias vezes ao dia.");
            return page;
        }

        Element list = main.appendElement("ol").addClass("mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3");

        listed.forEach(deal -> deal(
            list.appendElement("li").addClass("surface p-4"),
            deal,
            references));

        return page;
    }

    private static void pricedStores(Element main, PublicReferences references) {
        List<String> names = references.comparedStores();

        if (names.isEmpty()) {return;}

        main.appendElement("p").addClass("mt-2 max-w-2xl text-sm text-muted")
                .text("Mercados comparados: " + String.join(", ", names) + "."
                        + (references.hasDeliveringStores() ? " " + DELIVERY_FEE_NOTE : ""));
    }

    private static void cityLinks(Element main, PublicReferences references) {
        List<CityResponse> cities = references.citiesWithPrices();

        if (cities.isEmpty()) {return;}

        Element list = main.appendElement("nav")
                .attr("aria-label", "Ofertas por cidade")
                .addClass("mt-4")
                .appendElement("ul")
                .addClass("flex flex-wrap gap-x-4 gap-y-2 text-sm font-semibold");

        cities.forEach(city -> list.appendElement("li")
                .appendElement("a")
                .attr("href", CityDealsPath.of(city.name()))
                .text(city.name()));
    }

    private static void deal(Element card, DealResponse deal, PublicReferences references) {
        card.appendElement("h2").addClass("font-semibold").appendElement("a")
                .attr("href", ProductPagePath.of(deal.itemId(), deal.name()))
                .text(deal.name());

        card.appendElement("p").addClass("text-sm text-muted").text(deal.storeName());

        references.deliveryNote(deal.storeId()).ifPresent(note -> card.appendElement("p")
                .addClass("text-xs text-muted")
                .text(note));

        Element price = card.appendElement("p").addClass("mt-2 text-xl font-extrabold tabular-nums")
                .text(BrazilianFormat.currency(deal.price()));
        price.appendElement("span").addClass("ml-2 text-sm font-semibold text-success")
                .text("−" + deal.discountPercent() + "%");

        card.appendElement("p").addClass("text-xs text-muted")
                .text("Preço de sempre: " + BrazilianFormat.currency(deal.usualPrice()));
    }
}
