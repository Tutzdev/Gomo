package br.com.supermercados.prices.collection.sistemajj;

import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;

final class SistemaJjFeed {

    private final Element channel;

    SistemaJjFeed(String xml) {
        this.channel = Jsoup.parse(xml, "", Parser.xmlParser()).selectFirst("rss > channel");

        if (channel == null) {throw new IllegalStateException("Resposta da loja sem o catálogo de produtos");}
    }

    List<Item> items() {
        return channel.getElementsByTag("item").stream()
                .map(SistemaJjFeed::item)
                .toList();
    }

    private static Item item(Element item) {
        return new Item(
            text(item, "id"),
            text(item, "title"),
            text(item, "gtin"),
            text(item, "product_type"),
            text(item, "price"),
            text(item, "sale_price"),
            text(item, "sale_price_effective_date"),
            text(item, "availability"),
            text(item, "image_link"),
            text(item, "link"));
    }

    private static String text(Element item, String field) {
        Element element = item.getElementsByTag("g:" + field).first();

        return element == null ? "" : element.text().strip();
    }

    record Item(
            String id,
            String title,
            String gtin,
            String department,
            String price,
            String salePrice,
            String salePeriod,
            String availability,
            String image,
            String link) {}
}
