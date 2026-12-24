package br.com.supermercados.prices.basicitem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.com.supermercados.prices.catalog.CatalogKey;

public final class BasicItems {

    private static final List<BasicItem> ALL = Stream.of(
                BakeryItems.ALL,
                MeatItems.ALL,
                DairyItems.ALL,
                GroceryItems.ALL,
                ProduceItems.ALL,
                FrozenItems.ALL,
                SweetItems.ALL,
                BeverageItems.ALL,
                CleaningItems.ALL,
                HouseholdItems.ALL,
                HygieneItems.ALL,
                BabyItems.ALL,
                PetItems.ALL)
            .flatMap(List::stream)
            .toList();

    private static final Map<String, BasicItem> BY_SLUG = ALL.stream()
            .collect(Collectors.toUnmodifiableMap(BasicItem::slug, Function.identity()));

    private static final BasicItemSearch SEARCH = new BasicItemSearch(ALL);

    private BasicItems() {}

    public static List<BasicItem> all() {
        return ALL;
    }

    public static Optional<BasicItem> find(String slug) {
        return Optional.ofNullable(slug).map(BY_SLUG::get);
    }

    public static Optional<BasicItem> match(String productName) {
        String words = CatalogKey.words(productName);

        return ALL.stream().filter(item -> item.matches(words)).findFirst();
    }

    public static Optional<BasicItemMatch> matchPackage(
        String productName,
        String packageDescription,
        BigDecimal quantity,
        String unit) {

        return match(productName)
                .map(item -> new BasicItemMatch(
                    item,
                    item.packageAmount(productName, packageDescription, quantity, unit).orElse(null)))
                .filter(match -> match.packageAmount() != null || match.item().measure() == Measure.UN);
    }

    public static List<BasicItem> search(String query) {
        if (CatalogKey.words(query).isBlank()) {return ALL;}

        List<BasicItem> found = SEARCH.find(query);

        if (!found.isEmpty()) {return found;}

        return match(query).map(List::of).orElseGet(() -> SEARCH.findSimilar(query));
    }
}
