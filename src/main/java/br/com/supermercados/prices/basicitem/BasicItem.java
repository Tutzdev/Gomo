package br.com.supermercados.prices.basicitem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public record BasicItem(
        String slug,
        String name,
        String aisle,
        Measure measure,
        BigDecimal typicalAmount,
        Pattern includes,
        Pattern excludes,
        List<String> aliases,
        boolean soldByPiece) {

    private static final BigDecimal SMALLEST_TYPICAL_SHARE = new BigDecimal("0.5");
    private static final BigDecimal LARGEST_TYPICAL_SHARE = new BigDecimal("1.5");

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal TENTH = new BigDecimal("0.1");
    private static final BigDecimal LARGE_COUNT = BigDecimal.valueOf(50);

    public static BasicItem of(
        String slug,
        String name,
        String aisle,
        Measure measure,
        String typicalAmount,
        String includes,
        String excludedWords) {

        return new BasicItem(
            slug,
            name,
            aisle,
            measure,
            new BigDecimal(typicalAmount),
            Pattern.compile(includes),
            Pattern.compile("\\b(?:" + excludedWords + ")\\b"),
            List.of(),
            false);
    }

    public BasicItem alsoKnownAs(String... names) {
        return new BasicItem(
            slug,
            name,
            aisle,
            measure,
            typicalAmount,
            includes,
            excludes,
            List.of(names),
            soldByPiece);
    }

    public BasicItem soldByThePiece() {
        return new BasicItem(
            slug,
            name,
            aisle,
            measure,
            typicalAmount,
            includes,
            excludes,
            aliases,
            true);
    }

    public boolean matches(String words) {
        return includes.matcher(words).find() && !excludes.matcher(words).find();
    }

    public Optional<BigDecimal> packageAmount(
        String productName,
        String packageDescription,
        BigDecimal quantity,
        String unit) {

        return PackageSize.of(measure, productName, packageDescription, quantity, unit)
                .map(amount -> withPromotionalPacks(productName, amount))
                .or(() -> soldByPiece ? Optional.of(BigDecimal.ONE) : Optional.empty());
    }

    private BigDecimal withPromotionalPacks(String productName, BigDecimal amount) {
        boolean onePackage = measure != Measure.UN && typicalPackage(amount);

        return onePackage ? amount.multiply(PackageSize.packsTaken(productName)).stripTrailingZeros() : amount;
    }

    public UUID id() {
        return UUID.nameUUIDFromBytes(("basic-item:" + slug).getBytes(StandardCharsets.UTF_8));
    }

    public BigDecimal pricedAmount() {
        return switch (measure) {
            case KG, L -> typicalAmount.compareTo(TENTH) <= 0 ? TENTH : BigDecimal.ONE;
            case UN -> typicalAmount.compareTo(LARGE_COUNT) >= 0 ? HUNDRED : BigDecimal.ONE;
            case M -> BigDecimal.ONE;
        };
    }

    public String pricedMeasure() {
        BigDecimal amount = pricedAmount();

        return amount.compareTo(BigDecimal.ONE) == 0 ? measure.label() : measure.amountLabel(amount);
    }

    public String typicalLabel() {
        return measure.amountLabel(typicalAmount);
    }

    public boolean typicalPackage(BigDecimal amount) {
        if (amount == null) {return false;}

        BigDecimal share = amount.divide(typicalAmount, 4, RoundingMode.HALF_UP);

        return share.compareTo(SMALLEST_TYPICAL_SHARE) >= 0 && share.compareTo(LARGEST_TYPICAL_SHARE) <= 0;
    }
}
