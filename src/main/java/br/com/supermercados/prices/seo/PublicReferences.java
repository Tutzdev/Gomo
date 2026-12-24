package br.com.supermercados.prices.seo;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.util.StringUtils;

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

        return " " + inCity(defaultCityName);
    }

    private static String inCity(String cityName) {
        return (CITIES_WITH_ARTICLE.contains(cityName) ? "no " : "em ") + cityName;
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
                .flatMap(StoreResponse::servedCityIds)
                .collect(Collectors.toSet());

        return cities.content().stream()
                .filter(city -> priced.contains(city.id()))
                .toList();
    }

    List<String> comparedStores() {
        return pricedStoresInCity()
                .map(store -> store.name() + deliveryNote(store)
                        .map(note -> " (" + StringUtils.uncapitalize(note) + ")")
                        .orElse(""))
                .toList();
    }

    boolean hasDeliveringStores() {
        return pricedStoresInCity().anyMatch(this::deliversFromAnotherCity);
    }

    boolean servedOnlyByDelivery() {
        List<StoreResponse> priced = pricedStoresInCity().toList();

        return !priced.isEmpty() && priced.stream().allMatch(this::deliversFromAnotherCity);
    }

    Optional<String> deliveryNote(UUID storeId) {
        return stores.content().stream()
                .filter(store -> store.id().equals(storeId))
                .findFirst()
                .flatMap(this::deliveryNote);
    }

    private Optional<String> deliveryNote(StoreResponse store) {
        if (!deliversFromAnotherCity(store)) {return Optional.empty();}

        return cities.content().stream()
                .filter(city -> city.id().equals(store.cityId()))
                .findFirst()
                .map(origin -> "Fica " + inCity(origin.name()) + ", entrega " + inCity(defaultCityName));
    }

    private boolean deliversFromAnotherCity(StoreResponse store) {
        return store.serves(defaultCityId) && !store.cityId().equals(defaultCityId);
    }

    private Stream<StoreResponse> pricedStoresInCity() {
        return pricedStores().filter(store -> store.serves(defaultCityId));
    }

    private Stream<StoreResponse> pricedStores() {
        return stores.content().stream()
                .filter(store -> store.priceStatus() == StorePriceStatus.CURRENT);
    }
}
