package br.com.supermercados.prices.collection.olaclick;

import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.MissingNode;

final class OlaClickPage {

    private final Document document;
    private final ObjectMapper mapper;

    OlaClickPage(String html, ObjectMapper mapper) {
        this.document = Jsoup.parse(html);
        this.mapper = mapper;
    }

    String publishedAddress() {
        for (var script : document.select("script[type=application/ld+json]")) {
            String address = mapper.readTree(script.data()).path("address").path("streetAddress").asString("");

            if (!address.isBlank()) {return address;}
        }

        throw new IllegalStateException("Página da loja sem endereço publicado");
    }

    List<Category> categories() {
        var script = document.selectFirst("script#__NUXT_DATA__");

        if (script == null) {throw new IllegalStateException("Página da loja sem catálogo público");}

        JsonNode values = mapper.readTree(script.data());
        List<Category> categories = new ArrayList<>();

        for (JsonNode value : values) {
            if (value.isObject() && value.has("products") && value.has("slug") && value.has("type")) {
                categories.add(category(values, value));
            }
        }

        if (categories.isEmpty()) {throw new IllegalStateException("Catálogo público sem categorias");}

        return categories;
    }

    private static Category category(JsonNode values, JsonNode category) {
        List<Product> products = new ArrayList<>();

        for (JsonNode reference : field(values, category, "products")) {
            products.add(product(values, resolve(values, reference)));
        }

        return new Category(
            field(values, category, "name").asString(""),
            field(values, category, "slug").asString(""),
            "FAVORITE".equals(field(values, category, "type").asString("")),
            products);
    }

    private static Product product(JsonNode values, JsonNode product) {
        List<Variant> variants = new ArrayList<>();

        for (JsonNode reference : field(values, product, "product_variants")) {
            variants.add(variant(values, resolve(values, reference)));
        }

        JsonNode image = resolve(values, field(values, product, "images").path(0));

        return new Product(
            field(values, product, "name").asString("").strip(),
            field(values, product, "slug").asString(""),
            field(values, product, "description").asString(""),
            field(values, product, "visible").asBoolean(false),
            field(values, product, "stock_enabled").asBoolean(false),
            field(values, product, "modifier_categories_count").asInt(0) > 0,
            field(values, image, "image_url").asString(null),
            variants);
    }

    private static Variant variant(JsonNode values, JsonNode variant) {
        return new Variant(
            field(values, variant, "id").asString(""),
            field(values, variant, "name").asString("").strip(),
            field(values, variant, "price"),
            field(values, variant, "original_price"),
            field(values, variant, "stock"));
    }

    // O Nuxt grava cada valor uma única vez numa lista; cada campo guarda a posição do seu valor.
    private static JsonNode field(JsonNode values, JsonNode node, String name) {
        return resolve(values, node.path(name));
    }

    private static JsonNode resolve(JsonNode values, JsonNode reference) {
        if (!reference.isIntegralNumber() || reference.asInt() < 0) {return MissingNode.getInstance();}

        return values.path(reference.asInt());
    }

    record Category(
            String name,
            String slug,
            boolean favorite,
            List<Product> products) {}

    record Product(
            String name,
            String slug,
            String description,
            boolean visible,
            boolean stockEnabled,
            boolean hasOptions,
            String imageUrl,
            List<Variant> variants) {}

    record Variant(
            String id,
            String name,
            JsonNode price,
            JsonNode originalPrice,
            JsonNode stock) {}
}
