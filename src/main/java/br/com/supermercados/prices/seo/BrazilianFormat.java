package br.com.supermercados.prices.seo;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class BrazilianFormat {

    private static final Locale BRAZIL = Locale.of("pt", "BR");
    private static final ZoneId BRAZIL_TIME = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm", BRAZIL);

    private BrazilianFormat() {}

    static String currency(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(BRAZIL).format(value);
    }

    static String dateTime(Instant instant) {
        return DATE_TIME.format(instant.atZone(BRAZIL_TIME));
    }
}
