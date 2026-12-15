package br.com.supermercados.prices.catalog;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogBuilder {

    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogBuilder.class);

    private static final String UNITS = "(?:mililitros?|ml|litros?|lts?|l|quilos?|kg|gramas?|grs?|g|unidades?"
            + "|unids?\\.?|un\\.?|und)(?![\\p{L}\\d])";

    private static final Pattern SIZE_TEXT = Pattern.compile(
            "(?iu)(?<!\\d)(?<!\\d[.,])\\d+\\s*x\\s*(?=\\d)"
                    + "|\\b(?:c/|com|pack)\\s*\\d+\\s*(?:unidades?|unids?\\.?|un\\.?|und)?(?![\\p{L}\\d])"
                    + "|(?<![\\p{L}\\d&&[^xX]])(?<!\\d[.,])\\d+(?:[.,]\\d+)?\\s*" + UNITS
                    + "|(?<=[\\p{L}.,])(?<!\\d[.,])\\d+(?:[.,]\\d+)?" + UNITS);

    private static final Pattern PACKAGING_WORDS = Pattern.compile(
            "(?iu)(?<=\\p{L}[\\s,]{1,3})(?:em\\s+)?(?:caixa|cx|pack|multipack|embalagem|emb)(?:\\s+(?:de|c/|com))?"
                    + "(?=[\\s,.]*$)");

    private static final Pattern SALES_WORDS = Pattern.compile(
            "(?iu)(?<!\\p{L})(?:oferta|promocional|promo[çc][ãa]o|promo|emb(?:alagem|\\.)?\\s+econ[ôo]mica)(?!\\p{L})"
                    + "|\\([^)]*\\b(?:pedido|venda|m[úu]ltiplo|m[íi]nimo)\\b[^)]*\\)");

    private static final Pattern LOOSE_UNITS = Pattern.compile(
            "(?iu)(?<![\\p{L}\\d])(?:kgs?|grs?|gramas?|ml|lts?|litros?|un|unds?|unids?|unidades?)\\.?(?![\\p{L}\\d])");

    private static final Pattern TRAILING_CONNECTOR = Pattern.compile(
            "(?iu)(?:[\\s,]+(?:com|c/|de|da|do|das|dos|e|em|para|p/))+$");

    private static final String[][] ABBREVIATIONS = {
            {"(?iu)\\bleite\\s+(?:em\\s+)?p[oó]\\b", "Leite em Pó"},
            {"(?iu)\\btp\\.?\\s*(?=\\d)", "Tipo "},
            {"(?iu)\\bliq\\.?(?!\\p{L})", "Líquido"},
            {"(?iu)\\bdesn\\.?(?!\\p{L})", "Desnatado"},
            {"(?iu)\\bsemidesnatad(?!o)", "Semidesnatado"},
            {"(?iu)\\bjoao\\b", "João"},
            {"(?iu)\\bcreme\\s+dent\\.?(?!\\p{L})", "Creme Dental"},
            {"(?iu)\\bapar\\.?\\s+barb\\.?(?!\\p{L})", "Aparelho de Barbear"},
            {"(?iu)\\banti?\\.?\\s+bucal\\b", "Antisséptico Bucal"},
            {"(?iu)\\bamac\\.?(?!\\p{L})", "Amaciante"},
            {"(?iu)\\bbisc\\.?(?!\\p{L})", "Biscoito"},
            {"(?iu)\\brech\\.?(?!\\p{L})", "Recheado"},
            {"(?iu)\\bdesod\\.?(?!\\p{L})", "Desodorante"},
            {"(?iu)\\babs\\.(?!\\p{L})", "Absorvente"},
            {"(?iu)\\bachoc\\.?(?!\\p{L})", "Achocolatado"},
            {"(?iu)\\bcondic\\.?(?!\\p{L})", "Condicionador"},
            {"(?iu)\\bsh\\.(?!\\p{L})", "Shampoo"},
            {"(?iu)\\bconc\\.?(?!\\p{L})", "Concentrado"},
            {"(?iu)\\blimp\\.(?!\\p{L})", "Limpador"},
            {"(?iu)\\btint\\.?(?!\\p{L})", "Tintura"},
            {"(?iu)\\bchoc\\.?(?!\\p{L})", "Chocolate"},
            {"(?iu)\\bsabon\\.?(?!\\p{L})", "Sabonete"},
            {"(?iu)\\bdeterg\\.?(?!\\p{L})", "Detergente"},
            {"(?iu)\\bmarg\\.?(?!\\p{L})", "Margarina"},
            {"(?iu)\\breq\\.?(?!\\p{L})", "Requeijão"},
            {"(?iu)\\biog\\.?(?!\\p{L})", "Iogurte"},
            {"(?iu)\\bsalg\\.?(?!\\p{L})", "Salgadinho"},
            {"(?iu)\\bdesinf\\.?(?!\\p{L})", "Desinfetante"},
            {"(?iu)\\bcreme\\s+trat\\.?(?!\\p{L})", "Creme de Tratamento"},
            {"(?iu)\\bcreme\\s+pent\\.?(?!\\p{L})", "Creme de Pentear"},
            {"(?iu)\\bpapel\\s+hig\\.?(?!\\p{L})", "Papel Higiênico"},
            {"(?iu)\\bf\\.\\s*dupla\\b", "Folha Dupla"},
            {"(?iu)\\binset\\.?(?!\\p{L})", "Inseticida"},
            {"(?iu)\\brepel\\.?(?!\\p{L})", "Repelente"},
            {"(?iu)\\bodoriz\\.?(?!\\p{L})", "Odorizador"},
            {"(?iu)\\belet\\.(?!\\p{L})", "Elétrico"},
            {"(?iu)\\bcerv\\.?(?!\\p{L})", "Cerveja"},
            {"(?iu)\\bling\\.(?!\\p{L})", "Linguiça"},
            {"(?iu)\\bhambur\\.?(?!\\p{L})", "Hambúrguer"},
            {"(?iu)\\bbov\\.?(?!\\p{L})", "Bovino"},
            {"(?iu)\\bapar\\.(?!\\p{L})", "Aparelho"},
            {"(?iu)\\bshampo(?!\\p{L})", "Shampoo"},
    };
    private static final Pattern TRAILING_NUMBER = Pattern.compile("^(.*\\S)\\s+(\\d+(?:[.,]\\d+)?)$");

    private static final Pattern GENERIC_WORDS = Pattern.compile(
            "(?iu)(?<!\\p{L})(?:refrigerante|refrig\\.?|refri|refr\\.?|ref\\.?|(?:bebida|beb\\.?)(?!\\s*l[aá]ctea)|energ[ée]tic[oa]|energ\\.?"
                    + "|ener|repositor|lv|uht|lata|lt|pet|garrafa|gfa|vidro|descart[áa]vel|original|tradicional|tradic\\.?"
                    + "|trad\\.?|gelad[oa]|pct|pacote)(?!\\p{L})");

    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final int minimumStores;

    public CatalogBuilder(JdbcTemplate jdbc, Clock clock, @Value("${app.catalog.min-stores:2}") int minimumStores) {
        if (minimumStores < 1) {throw new IllegalArgumentException("app.catalog.min-stores must be positive");}

        this.jdbc = jdbc;
        this.clock = clock;
        this.minimumStores = minimumStores;
    }

    @Transactional
    public synchronized Summary rebuild() {
        Instant startedAt = clock.instant();

        List<Offer> offers = jdbc.query("""
                SELECT p.id, p.name, p.brand, p.category, p.image_url, latest.store_id, latest.source_product_name
                FROM (SELECT l.product_id, l.store_id, r.source_product_name
                      FROM latest_prices l JOIN price_records r ON r.id = l.price_record_id) latest
                JOIN products p ON p.id = latest.product_id
                JOIN stores s ON s.id = latest.store_id AND s.active
                """, (row, index) -> new Offer(row.getObject(1, UUID.class), row.getString(2), row.getString(3),
                row.getString(4), row.getString(5), row.getObject(6, UUID.class), row.getString(7)));

        CatalogKey keys = CatalogKey.learn(
            offers.stream().map(Offer::brand).toList(),
            offers.stream().map(Offer::name).distinct().toList());

        Map<UUID, CatalogKey.Identity> identities = new CatalogMatcher(keys).match(offers.stream()
                .map(offer -> new CatalogMatcher.Listing(offer.productId(), offer.storeId(), offer.name(),
                        offer.storeDescription()))
                .toList());

        Map<String, Group> groups = new LinkedHashMap<>();

        for (Offer offer : offers) {
            CatalogKey.Identity identity = identities.get(offer.productId());

            if (identity == null) {continue;}

            groups.computeIfAbsent(identity.key(), key -> new Group(identity)).add(offer);
        }

        List<Group> published = groups.values().stream().filter(group -> group.stores.size() >= minimumStores).toList();
        Map<String, String> spellings = Group.spellings(offers.stream().map(Offer::name).distinct().toList());
        Map<Group, String> names = Group.distinctNames(published, spellings);
        Map<String, String> brandSpellings = Group.brandSpellings(offers.stream().map(Offer::brand).toList());

        Timestamp now = Timestamp.from(startedAt);

        jdbc.batchUpdate("""
                INSERT INTO catalog_items (id, catalog_key, display_name, brand, size_label, category, image_url,
                    representative_product_id, search_text, store_count, active, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, ?)
                ON CONFLICT (catalog_key) DO UPDATE SET display_name = EXCLUDED.display_name,
                    brand = EXCLUDED.brand, size_label = EXCLUDED.size_label, category = EXCLUDED.category,
                    image_url = EXCLUDED.image_url, representative_product_id = EXCLUDED.representative_product_id,
                    search_text = EXCLUDED.search_text, store_count = EXCLUDED.store_count, active = TRUE,
                    updated_at = EXCLUDED.updated_at
                """, published, 500, (statement, group) -> {
            Offer representative = group.representative();
            String displayName = names.get(group);
            statement.setObject(1, UUID.randomUUID());
            statement.setString(2, group.identity.key());
            statement.setString(3, displayName);
            statement.setString(4, group.brandLabel(keys, brandSpellings));
            statement.setString(5, CatalogKey.sizeLabel(group.identity.size()));
            statement.setString(6, CatalogCategory.of(displayName, group.retailerCategories()));
            statement.setString(7, representative.imageUrl());
            statement.setObject(8, representative.productId());

            statement.setString(9, truncate(group.searchText(displayName), 1200));

            statement.setInt(10, group.stores.size());
            statement.setTimestamp(11, now);
        });

        int deactivated = jdbc.update("UPDATE catalog_items SET active = FALSE WHERE active AND updated_at < ?", now);

        Map<String, UUID> ids = new HashMap<>();

        jdbc.query("SELECT catalog_key, id FROM catalog_items WHERE active",
                row -> { ids.put(row.getString(1), row.getObject(2, UUID.class)); });

        jdbc.update("DELETE FROM catalog_item_products");
        List<Object[]> links = new ArrayList<>();

        for (Group group : published) {
            UUID itemId = ids.get(group.identity.key());
            group.products.keySet().forEach(productId -> links.add(new Object[] {productId, itemId}));
        }

        jdbc.batchUpdate("INSERT INTO catalog_item_products (product_id, catalog_item_id) VALUES (?, ?)", links);
        int relinked = relinkShoppingListItems();

        Summary summary = new Summary(offers.size(), published.size(), links.size(), deactivated);

        LOGGER.info("Catálogo genérico reconstruído: {} itens em {}+ mercados, {} SKUs vinculados, {} desativados, "
                + "{} itens de lista religados", summary.items(), minimumStores, summary.linkedProducts(),
                summary.deactivated(), relinked);

        return summary;
    }

    private int relinkShoppingListItems() {
        return jdbc.update("""
                UPDATE shopping_list_items item SET catalog_item_id = link.catalog_item_id
                FROM catalog_items previous, catalog_item_products link
                WHERE item.catalog_item_id = previous.id AND NOT previous.active
                  AND link.product_id = item.product_id
                  AND NOT EXISTS (SELECT 1 FROM shopping_list_items other
                                  WHERE other.shopping_list_id = item.shopping_list_id
                                    AND other.catalog_item_id = link.catalog_item_id)
                """);
    }

    private static String truncate(String value, int length) {
        return value.length() <= length ? value : value.substring(0, length);
    }

    static String titleCase(String value) {
        StringBuilder result = new StringBuilder();

        for (String word : value.toLowerCase(Locale.ROOT).split(" ")) {
            if (word.isEmpty()) {continue;}

            if (!result.isEmpty()) {result.append(' ');}

            boolean keepLower = word.length() <= 2 && Set.of("de", "da", "do", "e", "em", "c/").contains(word);
            boolean measure = word.matches("\\d.*");
            result.append(keepLower || measure ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }

        return result.toString();
    }

    public record Summary(
            int offers,
            int items,
            int linkedProducts,
            int deactivated) {}

    private record Offer(
            UUID productId,
            String name,
            String brand,
            String category,
            String imageUrl,
            UUID storeId,
            String storeDescription) {}

    static final class Group {
        private final CatalogKey.Identity identity;
        private final Map<UUID, Offer> products = new LinkedHashMap<>();
        private final Set<UUID> stores = new HashSet<>();

        Group(CatalogKey.Identity identity) {
            this.identity = identity;
        }

        void add(Offer offer) {
            products.putIfAbsent(offer.productId(), offer);
            stores.add(offer.storeId());
        }

        String searchText(String displayName) {
            String keyWords = identity.key().substring(0, identity.key().indexOf('|'));

            String kinds = products.values().stream()
                    .flatMap(offer -> CatalogKey.productKinds(offer.name()).stream())
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(" "));

            return (CatalogKey.words(displayName) + " " + keyWords + " " + kinds).strip();
        }

        Offer representative() {
            Comparator<Offer> quality = Comparator
                    .comparing((Offer offer) -> CatalogMatcher.cutAtErpLimit(offer.name()))
                    .thenComparing(offer -> offer.name().equals(offer.name().toUpperCase(Locale.ROOT)))
                    .thenComparing(offer -> offer.imageUrl() == null)
                    .thenComparingLong(offer -> offer.name().chars().filter(character -> character == '.').count())
                    .thenComparingInt(offer -> cleanName(offer.name()).length())
                    .thenComparing(Offer::name);

            return products.values().stream().min(quality).orElseThrow();
        }

        String displayName(Map<String, String> spellings) {
            if (identity.genericName() != null) {
                return accented(identity.genericName(), spellings) + " " + CatalogKey.sizeLabel(identity.size());
            }

            return CatalogSpelling.accented(genericName(displaySource(), identity));
        }

        String displaySource() {
            Comparator<String> quality = Comparator
                    .<String, Boolean>comparing(CatalogMatcher::cutAtErpLimit)
                    .thenComparing(text -> text.equals(text.toUpperCase(Locale.ROOT)))
                    .thenComparing(text -> text.chars().allMatch(character -> character < 128))
                    .thenComparingLong(text -> text.chars().filter(character -> character == '.').count())
                    .thenComparingInt(text -> cleanName(text).length())
                    .thenComparing(Comparator.naturalOrder());

            return products.values().stream().map(offer -> {
                String description = offer.storeDescription();

                boolean better = CatalogMatcher.cutAtErpLimit(offer.name()) && description != null
                        && !description.isBlank() && !CatalogMatcher.cutAtErpLimit(description)
                        && !CatalogKey.isBundle(description);

                return better ? description.strip() : offer.name();
            }).min(quality).orElseThrow();
        }

        static Map<Group, String> distinctNames(List<Group> groups, Map<String, String> spellings) {
            Map<Group, String> names = new HashMap<>();
            groups.forEach(group -> names.put(group, group.displayName(spellings)));
            Map<String, List<Group>> sameName = groups.stream().collect(Collectors.groupingBy(names::get));

            for (List<Group> colliding : sameName.values()) {
                if (colliding.size() < 2) {continue;}

                for (Group group : colliding) {
                    String name = names.get(group);
                    String size = CatalogKey.sizeLabel(group.identity.size());
                    List<String> nameWords = List.of(CatalogKey.words(name).split(" "));

                    List<String> missing = Arrays.stream(group.identity.key()
                                    .substring(0, group.identity.key().indexOf('|')).split(" "))
                            .filter(word -> word.length() >= 2 && nameWords.stream().noneMatch(
                                    present -> present.equals(word)
                                            || (present.length() >= 3 && word.startsWith(present))))
                            .map(word -> CatalogSpelling.accented(spellings.getOrDefault(word, titleCase(word))))
                            .toList();

                    if (missing.isEmpty() || !name.endsWith(size)) {continue;}

                    String base = name.substring(0, name.length() - size.length()).strip();
                    names.put(group, truncate(base + " " + String.join(" ", missing) + " " + size, 200));
                }
            }

            return names;
        }

        static Map<String, String> brandSpellings(Collection<String> declaredBrands) {
            Map<String, Map<String, Integer>> counts = new HashMap<>();

            for (String declared : declaredBrands) {
                if (declared == null || declared.isBlank()) {continue;}

                counts.computeIfAbsent(CatalogKey.words(declared), ignored -> new HashMap<>())
                        .merge(declared.strip().replaceAll("\\s+", " "), 1, Integer::sum);
            }

            Map<String, String> spellings = new HashMap<>();

            counts.forEach((brand, spelled) -> spellings.put(brand, spelled.entrySet().stream()
                    .max(Comparator.comparing((Map.Entry<String, Integer> entry) -> !entry.getKey().chars()
                                    .allMatch(character -> character < 128))
                            .thenComparing(entry -> !entry.getKey().equals(entry.getKey().toUpperCase(Locale.ROOT)))
                            .thenComparing(Map.Entry::getValue)
                            .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
                    .orElseThrow().getKey()));

            return spellings;
        }

        String brandLabel(CatalogKey keys, Map<String, String> brandSpellings) {
            String brand = identity.brand();

            if (brand == null && identity.genericName() == null) {
                brand = products.values().stream().map(Offer::brand).filter(keys::knownBrand)
                        .collect(Collectors.groupingBy(CatalogKey::words, Collectors.counting())).entrySet().stream()
                        .max(Map.Entry.<String, Long>comparingByValue().thenComparing(Map.Entry::getKey))
                        .map(Map.Entry::getKey).orElse(null);
            }

            if (brand == null) {return null;}

            String spelled = brandSpellings.getOrDefault(CatalogKey.words(brand), brand);

            boolean oneCase = spelled.equals(spelled.toUpperCase(Locale.ROOT))
                    || spelled.equals(spelled.toLowerCase(Locale.ROOT));

            return CatalogSpelling.accented(oneCase ? titleCase(spelled) : spelled);
        }

        static Map<String, String> spellings(Collection<String> retailerNames) {
            Map<String, Map<String, Integer>> counts = new HashMap<>();

            for (String retailerName : retailerNames) {
                for (String word : retailerName.split("[\\s/()-]+")) {
                    String key = CatalogKey.words(word);

                    if (key.isEmpty() || key.contains(" ")) {continue;}

                    counts.computeIfAbsent(key, ignored -> new HashMap<>()).merge(titleCase(word), 1, Integer::sum);
                }
            }

            Map<String, String> spellings = new HashMap<>();

            counts.forEach((key, spelled) -> spellings.put(key, spelled.entrySet().stream()
                    .max(Comparator.comparing((Map.Entry<String, Integer> entry) -> !entry.getKey().chars()
                                    .allMatch(character -> character < 128))
                            .thenComparing(Map.Entry::getValue)
                            .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
                    .orElseThrow().getKey()));

            return spellings;
        }

        static String accented(String genericName, Map<String, String> spellings) {
            StringBuilder name = new StringBuilder();

            for (String word : genericName.split(" ")) {
                if (!name.isEmpty()) {name.append(' ');}

                boolean keyWord = word.equals(CatalogKey.words(word));
                name.append(keyWord ? spellings.getOrDefault(word, titleCase(word)) : word);
            }

            return name.toString();
        }

        static String genericName(String retailerName, CatalogKey.Identity identity) {
            String name = SIZE_TEXT.matcher(cleanName(retailerName)).replaceAll(" ");

            if (name.equals(name.toUpperCase(Locale.ROOT))) {name = titleCase(name);}

            name = GENERIC_WORDS.matcher(name).replaceAll(" ");
            name = SALES_WORDS.matcher(name).replaceAll(" ");
            name = PACKAGING_WORDS.matcher(name).replaceAll(" ");
            name = LOOSE_UNITS.matcher(name).replaceAll(" ");

            for (String[] abbreviation : ABBREVIATIONS) {
                name = name.replaceAll(abbreviation[0], abbreviation[1]);
            }

            name = name.replaceAll("(?i)\\bcoca[\\s-]*cola\\b", "Coca-Cola")
                    .replaceAll("(?i)\\bcola\\s+(?=Coca-Cola)", "")
                    .replaceAll("\\s*,(?:\\s*,)+", ",")
                    .replaceAll("\\s+,", ",")
                    .replaceAll("\\s+", " ")
                    .replaceAll("^[\\s.,/-]+|[\\s.,/(-]+$", "")
                    .strip();

            name = withoutCutSize(name, identity.size());
            name = TRAILING_CONNECTOR.matcher(name).replaceAll("").strip();

            if (name.isBlank()) {name = titleCase(identity.key().substring(0, identity.key().indexOf('|')));}

            return truncate(name + " " + CatalogKey.sizeLabel(identity.size()), 200);
        }

        static String withoutCutSize(String name, String size) {
            int separator = size.indexOf('x');
            String measure = size.substring(separator + 1);
            Set<String> forms = new HashSet<>();

            if (measure.equals("UN")) {
                forms.add(size.substring(0, separator));
            } else {
                BigDecimal amount = new BigDecimal(measure.replaceAll("[A-Z]+$", ""));
                forms.add(amount.stripTrailingZeros().toPlainString());
                forms.add(amount.movePointLeft(3).stripTrailingZeros().toPlainString());
            }

            Matcher trailing = TRAILING_NUMBER.matcher(name);

            while (trailing.matches()) {
                String number = trailing.group(2).replace(',', '.');

                if (forms.stream().noneMatch(form -> form.startsWith(number))) {break;}

                name = trailing.group(1);
                trailing = TRAILING_NUMBER.matcher(name);
            }

            return name;
        }

        List<String> retailerCategories() {
            return products.values().stream()
                    .map(Offer::category)
                    .filter(category -> category != null && !category.isBlank())
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                    .entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                    .map(Map.Entry::getKey)
                    .toList();
        }

        private static String cleanName(String name) {
            return name.replaceAll("(?i)\\(pre[çc]o de 1 kg\\)", "1 kg")
                    .replaceAll("(?i)\\s*\\(s\\)", " ")
                    .replaceAll("(?i)\\b(gelad[oa]|geladinho)\\b", " ")
                    .replaceAll("\\s+", " ").strip();
        }
    }
}
