package br.com.supermercados.prices.collection;

public final class SourceRedirectedException extends IllegalStateException {

    public SourceRedirectedException(String message) {
        super(message);
    }
}
