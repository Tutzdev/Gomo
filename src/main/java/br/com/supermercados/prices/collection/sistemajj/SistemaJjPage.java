package br.com.supermercados.prices.collection.sistemajj;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class SistemaJjPage {

    private final Document document;
    private final ObjectMapper mapper;

    SistemaJjPage(String html, ObjectMapper mapper) {
        this.document = Jsoup.parse(html);
        this.mapper = mapper;
    }

    Address publishedAddress() {
        for (var script : document.select("script[type=application/ld+json]")) {
            for (JsonNode entry : mapper.readTree(script.data())) {
                if (!"GroceryStore".equals(entry.path("@type").asString(""))) {continue;}

                JsonNode address = entry.path("address");

                return new Address(
                    address.path("streetAddress").asString(""),
                    address.path("addressLocality").asString(""),
                    address.path("postalCode").asString(""));
            }
        }

        throw new IllegalStateException("Página da loja sem endereço publicado");
    }

    record Address(
            String street,
            String city,
            String postalCode) {}
}
