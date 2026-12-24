package br.com.supermercados.prices.seo;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.com.supermercados.prices.common.PageResponse;
import br.com.supermercados.prices.location.CityResponse;
import br.com.supermercados.prices.store.StorePriceStatus;
import br.com.supermercados.prices.store.StoreResponse;

record PublicReferences(
        PageResponse<CityResponse> cities,
        PageResponse<StoreResponse> stores,
        UUID defaultCityId,
        String defaultCityName) {

    private static final Set<String> CITIES_WITH_ARTICLE = Set.of("Rio de Janeiro");

    boolean hasDefaultCity() {
        return defaultCityId != null;
    }

    String inCity() {
        if (defaultCityName == null) {return "";}

        return (CITIES_WITH_ARTICLE.contains(defaultCityName) ? " no " : " em ") + defaultCityName;
    }

    PublicReferences in(CityResponse city) {
        return new PublicReferences(
            cities,
            stores,
            city.id(),
            city.name());
    }

    Optional<CityResponse> cityAt(String path) {
        return cities.content().stream()
                .filter(city -> CityDealsPath.of(city.name()).equals(path))
                .findFirst();
    }

    List<CityResponse> citiesWithPrices() {
        Set<UUID> priced = pricedStores()
                .map(StoreResponse::cityId)
                .collect(Collectors.toSet());

        return cities.content().stream()
                .filter(city -> priced.contains(city.id()))
                .toList();
    }

    List<String> pricedStoreNames() {
        return pricedStores()
                .filter(store -> store.cityId().equals(defaultCityId))
                .map(StoreResponse::name)
                .toList();
    }

    private Stream<StoreResponse> pricedStores() {
        return stores.content().stream()
                .filter(store -> store.priceStatus() == StorePriceStatus.CURRENT);
    }
}
