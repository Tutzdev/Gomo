package br.com.supermercados.prices.collection.instabuy;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class InstabuyPage {

    private static final Pattern PUSH = Pattern.compile(
        "<script>self\\.__next_f\\.push\\((\\[.*?])\\)</script>",
        Pattern.DOTALL);

    private static final Pattern DEPARTMENT = Pattern.compile("\"(/cat/[A-Za-z0-9_-]+)\"");
    private static final Pattern SUBCATEGORY = Pattern.compile("\"(/sub/[A-Za-z0-9_-]+/[A-Za-z0-9_-]+)\"");
    private static final String PRODUCT_KEY = "\"item_type\":\"product\"";
    private static final String STORE_KEY = "\"cnpj\":\"";

    private final String payload;
    private final ObjectMapper mapper;

    InstabuyPage(String html, ObjectMapper mapper) {
        this.mapper = mapper;
        this.payload = payload(html, mapper);
    }

    Identity identity() {
        int index = payload.indexOf(STORE_KEY);

        if (index < 0) {throw new IllegalStateException("Página sem identificação da loja");}

        JsonNode store = mapper.readTree(objectAround(payload, index));
        JsonNode address = store.path("address");

        return new Identity(
            store.path("cnpj").asString(""),
            address.path("street").asString("") + ", " + address.path("street_number").asString(""),
            address.path("city").asString(""));
    }

    List<JsonNode> products() {
        List<JsonNode> products = new ArrayList<>();
        int index = payload.indexOf(PRODUCT_KEY);

        while (index >= 0) {
            products.add(mapper.readTree(objectAround(payload, index)));
            index = payload.indexOf(PRODUCT_KEY, index + PRODUCT_KEY.length());
        }

        return products;
    }

    Set<String> departmentPaths() {
        return paths(DEPARTMENT);
    }

    Set<String> subcategoryPaths() {
        return paths(SUBCATEGORY);
    }

    private Set<String> paths(Pattern pattern) {
        Set<String> paths = new LinkedHashSet<>();
        Matcher matcher = pattern.matcher(payload);

        while (matcher.find()) {
            paths.add(matcher.group(1));
        }

        return paths;
    }

    private static String payload(String html, ObjectMapper mapper) {
        StringBuilder payload = new StringBuilder();
        Matcher matcher = PUSH.matcher(html);

        while (matcher.find()) {
            JsonNode chunk = mapper.readTree(matcher.group(1));

            if (chunk.path(1).isString()) {payload.append(chunk.path(1).asString());}
        }

        if (payload.isEmpty()) {throw new IllegalStateException("Página sem dados públicos da loja");}

        return payload.toString();
    }

    private static String objectAround(String text, int index) {
        int start = objectStart(text, index);
        int depth = 0;
        boolean inString = false;

        for (int position = start; position < text.length(); position++) {
            char current = text.charAt(position);

            if (current == '"' && text.charAt(position - 1) != '\\') {inString = !inString;}

            if (inString) {continue;}

            if (current == '{') {depth++;}

            if (current == '}' && --depth == 0) {return text.substring(start, position + 1);}
        }

        throw new IllegalStateException("Objeto sem fim na página");
    }

    private static int objectStart(String text, int index) {
        int depth = 0;

        for (int position = index; position >= 0; position--) {
            char current = text.charAt(position);

            if (current == '}') {depth++;}

            if (current == '{' && depth-- == 0) {return position;}
        }

        throw new IllegalStateException("Objeto sem início na página");
    }

    record Identity(
            String cnpj,
            String street,
            String city) {}
}
