package br.com.supermercados.prices.seo;

import java.util.UUID;

import br.com.supermercados.prices.common.PageResponse;
import br.com.supermercados.prices.location.CityResponse;
import br.com.supermercados.prices.store.StoreResponse;

record PublicReferences(
        PageResponse<CityResponse> cities,
        PageResponse<StoreResponse> stores,
        UUID defaultCityId,
        String defaultCityName) {

    boolean hasDefaultCity() {
        return defaultCityId != null;
    }

    String inCity() {
        return defaultCityName == null ? "" : " em " + defaultCityName;
    }
}
