package br.com.supermercados.prices.collection.deliveryon;

import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class DeliveryOnPage {

    private final Document document;
    private final ObjectMapper mapper;

    DeliveryOnPage(String html, ObjectMapper mapper) {
        this.document = Jsoup.parse(html);
        this.mapper = mapper;
    }

    String publishedAddress() {
        for (var script : document.select("script[type=application/ld+json]")) {
            JsonNode address = mapper.readTree(script.data()).path("address");
            String street = address.path("streetAddress").asString("");
            String locality = address.path("addressLocality").asString("");

            if (!street.isBlank() && !locality.isBlank()) {return street + ", " + locality;}
        }

        throw new IllegalStateException("Página da loja sem endereço publicado");
    }

    List<Category> categories() {
        Element menu = document.selectFirst("#seo-content section[aria-label=Cardápio]");

        if (menu == null) {throw new IllegalStateException("Página da loja sem cardápio público");}

        List<Category> categories = new ArrayList<>();

        for (Element section : menu.select("> section")) {
            Element title = section.selectFirst("> h2");

            if (title == null) {continue;}

            List<Listing> listings = new ArrayList<>();

            for (Element article : section.select("> article")) {
                Element heading = article.selectFirst("> h3");
                Element description = article.selectFirst("> p");

                if (heading == null) {continue;}

                listings.add(new Listing(
                    heading.text(),
                    description == null ? "" : description.text()));
            }

            categories.add(new Category(title.text().strip(), listings));
        }

        if (categories.isEmpty()) {throw new IllegalStateException("Cardápio público sem categorias");}

        return categories;
    }

    record Category(
            String name,
            List<Listing> listings) {}

    record Listing(
            String text,
            String description) {}
}
