package br.com.supermercados.prices.seo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.common.PageRequests;
import br.com.supermercados.prices.common.PageResponse;
import br.com.supermercados.prices.location.CityResponse;
import br.com.supermercados.prices.location.LocationService;
import br.com.supermercados.prices.store.StorePriceStatus;
import br.com.supermercados.prices.store.StoreResponse;
import br.com.supermercados.prices.store.StoreService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class PublicReferenceService {

    private static final int REFERENCE_PAGE_SIZE = 100;
    private static final Sort BY_NAME = Sort.by("name", "id");

    private final LocationService locations;
    private final StoreService stores;

    @Transactional(readOnly = true)
    PublicReferences load() {
        PageResponse<CityResponse> cities = PageResponse.from(locations.findCities(
            null,
            PageRequests.create(0, REFERENCE_PAGE_SIZE, BY_NAME)));

        PageResponse<StoreResponse> listed = PageResponse.from(stores.findListedStores(
            null,
            PageRequests.create(0, REFERENCE_PAGE_SIZE, BY_NAME)));

        UUID cityId = busiestCityId(listed.content());

        return new PublicReferences(
            cities,
            listed,
            cityId,
            cityName(cities.content(), cityId));
    }

    static UUID busiestCityId(List<StoreResponse> listed) {
        Map<UUID, Integer> currentStores = new LinkedHashMap<>();

        for (StoreResponse store : listed) {
            if (store.priceStatus() == StorePriceStatus.CURRENT) {currentStores.merge(store.cityId(), 1, Integer::sum);}
        }

        return currentStores.entrySet().stream()
                .reduce((busiest, next) -> next.getValue() > busiest.getValue() ? next : busiest)
                .map(Map.Entry::getKey)
                .orElseGet(() -> listed.isEmpty() ? null : listed.getFirst().cityId());
    }

    private static String cityName(List<CityResponse> cities, UUID cityId) {
        return cities.stream()
                .filter(city -> city.id().equals(cityId))
                .map(CityResponse::name)
                .findFirst()
                .orElse(null);
    }
}
