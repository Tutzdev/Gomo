package br.com.supermercados.prices.collection.instadelivery;

import java.util.ArrayList;
import java.util.List;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class InstaDeliveryCatalog {

    private final JsonNode store;

    InstaDeliveryCatalog(String json, ObjectMapper mapper) {
        this.store = mapper.readTree(json);
    }

    String publishedAddress() {
        String address = store.path("address").asString("").strip();

        if (address.isBlank()) {throw new IllegalStateException("Loja sem endereço publicado");}

        return address;
    }

    List<Group> groups() {
        List<Group> groups = new ArrayList<>();

        for (JsonNode group : store.path("groups")) {
            groups.add(group(group));
        }

        if (groups.isEmpty()) {throw new IllegalStateException("Loja sem grupos de produtos");}

        return groups;
    }

    private static Group group(JsonNode group) {
        List<Item> items = new ArrayList<>();

        for (JsonNode item : group.path("itens")) {
            items.add(item(item));
        }

        return new Group(
            group.path("name").asString("").strip(),
            group.path("is_invisible").asInt(0) == 0,
            items);
    }

    private static Item item(JsonNode item) {
        return new Item(
            item.path("id").asString(""),
            item.path("name").asString("").strip(),
            item.path("type").asInt(0),
            item.path("price1"),
            item.path("strike_price"),
            item.path("is_invisible").asInt(0) == 0 && item.path("is_delivery").asBoolean(true),
            !item.path("complementos").isEmpty(),
            item.path("image").asString(null));
    }

    record Group(
            String name,
            boolean visible,
            List<Item> items) {}

    record Item(
            String id,
            String name,
            int type,
            JsonNode price,
            JsonNode strikePrice,
            boolean visible,
            boolean hasOptions,
            String imageUrl) {}
}
