package br.com.supermercados.prices.price;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;

import br.com.supermercados.prices.common.ApiException;

public record PriceRange(BigDecimal minimum, BigDecimal maximum) {

    public static final PriceRange ANY = new PriceRange(null, null);

    private static final BigDecimal LIMIT = new BigDecimal("100000");
    private static final int MAXIMUM_SCALE = 2;

    public PriceRange {
        requireValid(minimum);
        requireValid(maximum);

        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O preço mínimo não pode ser maior que o máximo.");
        }
    }

    public boolean isOpen() {
        return minimum == null && maximum == null;
    }

    public boolean contains(BigDecimal price) {
        boolean aboveMinimum = minimum == null || price.compareTo(minimum) >= 0;
        boolean belowMaximum = maximum == null || price.compareTo(maximum) <= 0;

        return aboveMinimum && belowMaximum;
    }

    private static void requireValid(BigDecimal price) {
        if (price == null) {return;}

        if (price.signum() < 0 || price.scale() > MAXIMUM_SCALE || price.compareTo(LIMIT) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Faixa de preço inválida.");
        }
    }
}
