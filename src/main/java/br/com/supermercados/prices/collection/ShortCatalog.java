package br.com.supermercados.prices.collection;

import java.util.ArrayList;
import java.util.List;

final class ShortCatalog {

    private static final String WARNING = "Catálogo curto: ";
    private static final double MINIMUM_RATIO = 0.5;

    private ShortCatalog() {}

    static CollectedCatalog flag(CollectedCatalog catalog, int usualCount) {
        if (catalog.foundCount() >= usualCount * MINIMUM_RATIO) {return catalog;}

        List<String> warnings = new ArrayList<>();
        warnings.add(WARNING + catalog.foundCount() + " itens, contra até " + usualCount + " nos últimos dias.");
        warnings.addAll(catalog.warnings());

        return new CollectedCatalog(
            catalog.store(),
            catalog.products(),
            catalog.foundCount(),
            catalog.collectedAt(),
            warnings);
    }

    static boolean isReportedIn(CollectionRunResponse run) {
        return run.errorMessage() != null && run.errorMessage().startsWith(WARNING);
    }
}
