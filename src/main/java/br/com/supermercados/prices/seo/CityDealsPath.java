package br.com.supermercados.prices.seo;

final class CityDealsPath {

    static final String PREFIX = "/ofertas/";

    private CityDealsPath() {}

    static String of(String cityName) {
        return PREFIX + ProductPagePath.slug(cityName);
    }
}
