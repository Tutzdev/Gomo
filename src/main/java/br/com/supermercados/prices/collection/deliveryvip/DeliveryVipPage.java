package br.com.supermercados.prices.collection.deliveryvip;

import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

final class DeliveryVipPage {

    private static final String CATEGORY = "section[id^=storefront_store_catalog_category_]";
    private static final String PRODUCT_ID = "storefront_store_catalog_product_";

    private final Document document;

    DeliveryVipPage(String html) {
        this.document = Jsoup.parse(html);
    }

    String text() {
        return document.text();
    }

    List<Category> categories() {
        List<Category> categories = document.select(CATEGORY).stream()
                .map(DeliveryVipPage::category)
                .toList();

        if (categories.isEmpty()) {throw new IllegalStateException("Vitrine sem categorias");}

        return categories;
    }

    List<Product> products() {
        return document.select("a[id^=" + PRODUCT_ID + "]").stream()
                .map(DeliveryVipPage::product)
                .toList();
    }

    private static Category category(Element section) {
        Element frame = section.selectFirst("turbo-frame[src^=/catalog/products]");

        if (frame == null) {throw new IllegalStateException("Categoria sem endereço de produtos");}

        return new Category(text(section, "h2"), frame.attr("src"));
    }

    private static Product product(Element card) {
        List<String> prices = card.select("div").stream()
                .map(Element::ownText)
                .filter(text -> text.contains("R$"))
                .toList();

        Element image = card.selectFirst("img[src^=https://]");

        return new Product(
            card.id().substring(PRODUCT_ID.length()),
            text(card, "h3"),
            text(card, "p"),
            prices,
            image == null ? null : image.attr("src"));
    }

    private static String text(Element element, String selector) {
        Element found = element.selectFirst(selector);

        return found == null ? "" : found.text().strip();
    }

    record Category(String name, String productsPath) {}

    record Product(
            String id,
            String name,
            String description,
            List<String> prices,
            String imageUrl) {}
}
