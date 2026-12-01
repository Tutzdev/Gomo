package br.com.supermercados.prices.collection.atacadao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.com.supermercados.prices.collection.CatalogCheckpoint;
import br.com.supermercados.prices.collection.CollectedProduct;
import tools.jackson.databind.JsonNode;

final class AtacadaoCategoryReading {

    private final String path;
    private final Map<String, CollectedProduct> products = new LinkedHashMap<>();
    private final Map<String, String> rejections = new LinkedHashMap<>();
    private final List<String> warnings = new ArrayList<>();
    private int total = -1;

    AtacadaoCategoryReading(String path) {
        this.path = path;
    }

    void add(JsonNode product, AtacadaoProductParser parser, String seller) {
        String sku = product.path("sku").asString("");
        String identity = sku.isBlank() ? product.toString() : sku;

        if (contains(identity)) {return;}

        try {
            products.put(identity, parser.parse(product, seller));
        } catch (RuntimeException exception) {
            rejections.put(identity, "Produto Atacadão " + sku + ": " + exception.getMessage());
        }
    }

    void merge(AtacadaoCategoryReading other) {
        other.products.forEach((identity, product) -> {
            if (!contains(identity)) {products.put(identity, product);}
        });

        other.rejections.forEach((identity, rejection) -> {
            if (!contains(identity)) {rejections.put(identity, rejection);}
        });

        warnings.addAll(other.warnings);
    }

    void warn(String warning) {
        warnings.add(warning);
    }

    void informTotal(int informedTotal) {
        if (informedTotal >= 0) {total = informedTotal;}
    }

    boolean isComplete() {
        return total >= 0 && size() >= total;
    }

    int size() {
        return products.size() + rejections.size();
    }

    Optional<String> missingRecords() {
        if (total < 0 || isComplete()) {return Optional.empty();}

        return Optional.of("Categoria " + path + " incompleta: total informado " + total
                + ", lidos " + size() + " sem contar repetidos, faltam " + (total - size()) + ".");
    }

    CatalogCheckpoint.Category toCategory() {
        List<String> messages = new ArrayList<>(warnings);
        messages.addAll(rejections.values());
        missingRecords().ifPresent(messages::add);

        return new CatalogCheckpoint.Category(List.copyOf(products.values()), size(), messages);
    }

    private boolean contains(String identity) {
        return products.containsKey(identity) || rejections.containsKey(identity);
    }
}
