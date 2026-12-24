package br.com.supermercados.prices.collection.mercafacil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class MercafacilPage {

    private static final Pattern FLIGHT = Pattern.compile("self\\.__next_f\\.push\\((\\[1,.*?\\])\\)", Pattern.DOTALL);
    private final Map<String, JsonNode> records = new LinkedHashMap<>();

    MercafacilPage(String html, ObjectMapper mapper) {
        StringBuilder content = new StringBuilder();

        for (var script : Jsoup.parse(html).select("script")) {
            var matches = FLIGHT.matcher(script.data());

            while (matches.find()) {
                content.append(mapper.readTree(matches.group(1)).path(1).asString());
            }
        }

        readRows(content.toString(), mapper);

        if (records.isEmpty()) {throw new IllegalStateException("A página pública não contém um catálogo reconhecido");}
    }

    private void readRows(String content, ObjectMapper mapper) {
        int position = 0;

        while (position < content.length()) {
            int separator = content.indexOf(':', position);

            if (separator < 0) {return;}

            if (content.startsWith("T", separator + 1)) {
                position = endOfText(content, separator + 2);
                continue;
            }

            int lineBreak = content.indexOf('\n', separator);
            int end = lineBreak < 0 ? content.length() : lineBreak;
            String json = content.substring(separator + 1, end);

            if (json.startsWith("{") || json.startsWith("[")) {
                records.put(content.substring(position, separator).strip(), mapper.readTree(json));
            }

            position = end + 1;
        }
    }

    private static int endOfText(String content, int lengthStart) {
        int comma = content.indexOf(',', lengthStart);
        int remainingBytes = Integer.parseInt(content.substring(lengthStart, comma), 16);
        int position = comma + 1;

        while (remainingBytes > 0 && position < content.length()) {
            int character = content.codePointAt(position);
            remainingBytes -= utf8Length(character);
            position += Character.charCount(character);
        }

        return position;
    }

    private static int utf8Length(int character) {
        if (character < 0x80) {return 1;}

        if (character < 0x800) {return 2;}

        return character < 0x10000 ? 3 : 4;
    }

    List<JsonNode> objects(String typename) {
        Map<String, JsonNode> matches = new LinkedHashMap<>();
        records.values().forEach(record -> visit(record, typename, matches));

        return List.copyOf(matches.values());
    }

    List<JsonNode> departments() {
        List<JsonNode> departments = objects("StoreDepartment");

        return departments.isEmpty() ? objects("ShowcaseDepartment") : departments;
    }

    JsonNode pagination() {
        List<JsonNode> matches = new ArrayList<>();
        records.values().forEach(record -> findPagination(record, matches));

        return matches.stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Catálogo sem paginação verificável"));
    }

    JsonNode resolve(JsonNode node) {
        if (node.isString() && node.asString().matches("\\$[0-9a-f]+")) {
            return records.getOrDefault(node.asString().substring(1), node);
        }

        return node;
    }

    private void visit(JsonNode node, String typename, Map<String, JsonNode> matches) {
        if (typename.equals(node.path("__typename").asString())) {
            matches.putIfAbsent(node.path("id").asString(), node);
        }

        if (node.isArray() || node.isObject()) {node.forEach(child -> visit(child, typename, matches));}
    }

    private void findPagination(JsonNode node, List<JsonNode> matches) {
        if (node.path("pagination").isObject()) {matches.add(node.path("pagination"));}

        if (node.isArray() || node.isObject()) {node.forEach(child -> findPagination(child, matches));}
    }
}
