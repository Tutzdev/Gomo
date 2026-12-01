package br.com.supermercados.prices.basicitem;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;

import br.com.supermercados.prices.catalog.CatalogKey;

final class BasicItemSearch {

    private static final Set<String> CONNECTORS = Set.of("DE", "DA", "DO", "E", "EM", "COM", "PARA");

    private static final Map<String, String> UNITS = Map.of(
        "LITRO", "L",
        "LT", "L",
        "KILO", "KG",
        "QUILO", "KG",
        "GRAMA", "G",
        "GR", "G",
        "UNIDADE", "UN");

    private static final String SIZE_TERM = "\\d+|KG|G|ML|L|UN";
    private static final String NUMBER_NEXT_TO_LETTER = "(?<=\\d)(?=[A-Z])|(?<=[A-Z])(?=\\d)";

    private static final int SHORTEST_PLURAL = 4;
    private static final int SHORTEST_WORD_WITH_TYPO = 6;

    private final List<Entry> entries;

    BasicItemSearch(List<BasicItem> items) {
        this.entries = items.stream().map(Entry::of).toList();
    }

    List<BasicItem> find(String query) {
        List<String> terms = terms(query);
        List<BasicItem> found = findTerms(terms);

        return found.isEmpty() ? findTerms(withoutSizes(terms)) : found;
    }

    List<BasicItem> findSimilar(String query) {
        return ranked(withoutSizes(terms(query)), BasicItemSearch::looksLike);
    }

    private List<BasicItem> findTerms(List<String> terms) {
        return Stream.of(
                    filtered(entry -> entry.aisleWords().equals(terms)),
                    ranked(terms, String::equals),
                    ranked(terms, BasicItemSearch::startsWith),
                    filtered(entry -> !terms.isEmpty() && entry.aisleWords().containsAll(terms)))
                .filter(found -> !found.isEmpty())
                .findFirst()
                .orElse(List.of());
    }

    private List<BasicItem> filtered(Predicate<Entry> condition) {
        return entries.stream().filter(condition).map(Entry::item).toList();
    }

    private List<BasicItem> ranked(List<String> terms, BiPredicate<String, String> matches) {
        if (terms.isEmpty()) {return List.of();}

        return entries.stream()
                .filter(entry -> containsAll(entry.knownWords(), terms, matches))
                .sorted(Comparator.comparing(entry -> entry.relevance(terms, matches)))
                .map(Entry::item)
                .toList();
    }

    private static boolean containsAll(
        List<String> words,
        List<String> terms,
        BiPredicate<String, String> matches) {

        return terms.stream().allMatch(term -> words.stream().anyMatch(word -> matches.test(word, term)));
    }

    private static List<String> terms(String text) {
        String words = CatalogKey.words(text).replaceAll(NUMBER_NEXT_TO_LETTER, " ");

        return Arrays.stream(words.split(" "))
                .filter(word -> !word.isEmpty() && !CONNECTORS.contains(word))
                .map(BasicItemSearch::singular)
                .map(word -> UNITS.getOrDefault(word, word))
                .toList();
    }

    private static List<String> withoutSizes(List<String> terms) {
        return terms.stream().filter(term -> !term.matches(SIZE_TERM)).toList();
    }

    private static String singular(String word) {
        if (word.length() < SHORTEST_PLURAL || !word.endsWith("S")) {return word;}

        if (word.matches(".*(?:OES|AES|AOS)")) {return word.substring(0, word.length() - 3) + "AO";}

        if (word.matches(".*[AEO]IS")) {return word.substring(0, word.length() - 2) + "L";}

        if (word.endsWith("NS")) {return word.substring(0, word.length() - 2) + "M";}

        if (word.matches(".{3,}[RZ]ES")) {return word.substring(0, word.length() - 2);}

        return word.substring(0, word.length() - 1);
    }

    private static boolean startsWith(String word, String term) {
        return Character.isDigit(term.charAt(0)) ? word.equals(term) : word.startsWith(term);
    }

    private static boolean looksLike(String word, String term) {
        return startsWith(word, term) || term.length() >= SHORTEST_WORD_WITH_TYPO && oneEditApart(word, term);
    }

    private static boolean oneEditApart(String word, String term) {
        String longer = word.length() >= term.length() ? word : term;
        String shorter = word.length() >= term.length() ? term : word;

        if (longer.length() - shorter.length() > 1) {return false;}

        int difference = 0;

        while (difference < shorter.length() && longer.charAt(difference) == shorter.charAt(difference)) {
            difference++;
        }

        if (difference == shorter.length()) {return true;}

        int resumeAt = longer.length() == shorter.length() ? difference + 1 : difference;

        return longer.substring(difference + 1).equals(shorter.substring(resumeAt));
    }

    private enum Relevance {
        SAME_NAME,
        NAME_START,
        POPULAR_NAME_START,
        NAME_WORDS,
        POPULAR_NAME_WORDS
    }

    private record Entry(
            BasicItem item,
            List<List<String>> names,
            List<String> nameWords,
            List<String> knownWords,
            List<String> aisleWords) {

        static Entry of(BasicItem item) {
            List<List<String>> names = Stream.concat(Stream.of(item.name()), item.aliases().stream())
                    .map(BasicItemSearch::terms)
                    .toList();

            return new Entry(
                item,
                names,
                names.getFirst(),
                names.stream().flatMap(List::stream).distinct().toList(),
                terms(item.aisle()));
        }

        Relevance relevance(List<String> terms, BiPredicate<String, String> matches) {
            if (names.contains(terms)) {return Relevance.SAME_NAME;}

            if (startsWithAll(nameWords, terms, matches)) {return Relevance.NAME_START;}

            if (names.stream().anyMatch(name -> startsWithAll(name, terms, matches))) {
                return Relevance.POPULAR_NAME_START;
            }

            return containsAll(nameWords, terms, matches) ? Relevance.NAME_WORDS : Relevance.POPULAR_NAME_WORDS;
        }

        private static boolean startsWithAll(
            List<String> name,
            List<String> terms,
            BiPredicate<String, String> matches) {

            return terms.size() <= name.size() && containsAll(name.subList(0, terms.size()), terms, matches);
        }
    }
}
