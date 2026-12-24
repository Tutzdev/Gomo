package br.com.supermercados.prices.store;

import br.com.supermercados.prices.common.ApiException;
import br.com.supermercados.prices.location.LocationService;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
import br.com.supermercados.prices.price.PricePolicy;
import br.com.supermercados.prices.price.PriceRecordRepository;
import br.com.supermercados.prices.price.StorePriceUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;
    private final StoreDeliveryRepository deliveryRepository;
    private final ChainRepository chainRepository;
    private final LocationService locationService;
    private final PriceRecordRepository prices;
    private final PricePolicy pricePolicy;
    private final Clock clock;

    public Page<ChainResponse> findChains(Pageable pageable) {
        return chainRepository.findAll(pageable).map(ChainResponse::from);
    }

    public Page<StoreResponse> findActiveStores(UUID cityId, Pageable pageable) {
        if (cityId == null) {return withPriceUpdates(storeRepository.findByActiveTrue(pageable));}

        locationService.requireCity(cityId);

        return withPriceUpdates(storeRepository.findPricedActiveStoresServing(cityId, pageable));
    }

    public Page<StoreResponse> findListedStores(UUID cityId, Pageable pageable) {
        List<StoreResponse> listed = findStoresWithStatus(cityId, Pageable.unpaged(pageable.getSort()))
                .filter(StoreService::hasUsablePrices)
                .toList();

        int from = (int) Math.min(pageable.getOffset(), listed.size());
        int to = Math.min(from + pageable.getPageSize(), listed.size());

        return new PageImpl<>(listed.subList(from, to), pageable, listed.size());
    }

    public Page<StoreResponse> findStoresWithStatus(UUID cityId, Pageable pageable) {
        if (cityId != null) {locationService.requireCity(cityId);}

        Page<Store> stores = cityId == null ? storeRepository.findByActiveTrue(pageable)
                : storeRepository.findActiveStoresServing(cityId, pageable);

        if (stores.isEmpty()) {return stores.map(StoreResponse::from);}

        List<UUID> storeIds = stores.stream().map(Store::getId).toList();
        Map<UUID, Instant> updates = lastPriceUpdates(storeIds);
        Map<UUID, List<StoreDeliveryResponse>> deliveries = deliveries(storeIds);

        return stores.map(store -> withStatus(
            store,
            updates.get(store.getId()),
            deliveries.getOrDefault(store.getId(), List.of())));
    }

    private static boolean hasUsablePrices(StoreResponse store) {
        return store.priceStatus() != StorePriceStatus.NO_PRICES;
    }

    public StoreResponse findStore(UUID storeId) {
        Store store = requireStore(storeId);

        return withStatus(
            store,
            lastPriceUpdates(List.of(storeId)).get(storeId),
            deliveries(List.of(storeId)).getOrDefault(storeId, List.of()));
    }

    private StoreResponse withStatus(Store store, Instant lastUpdate, List<StoreDeliveryResponse> deliveries) {
        StorePriceStatus status = lastUpdate == null ? StorePriceStatus.NO_PRICES
                : lastUpdate.isAfter(clock.instant().minus(pricePolicy.maxAge())) ? StorePriceStatus.CURRENT
                : StorePriceStatus.OUTDATED;

        return StoreResponse.from(store, lastUpdate, status, deliveries);
    }

    private Map<UUID, List<StoreDeliveryResponse>> deliveries(List<UUID> storeIds) {
        return deliveryRepository.findByStores(storeIds).stream()
                .collect(Collectors.groupingBy(
                    delivery -> delivery.getId().storeId(),
                    Collectors.mapping(StoreDeliveryResponse::from, Collectors.toList())));
    }

    private Map<UUID, Instant> lastPriceUpdates(List<UUID> storeIds) {
        return prices.findStoreUpdates(storeIds).stream()
                .filter(update -> update.collectedAt() != null)
                .collect(Collectors.toMap(StorePriceUpdate::storeId, StorePriceUpdate::collectedAt));
    }

    private Page<StoreResponse> withPriceUpdates(Page<Store> stores) {
        if (stores.isEmpty()) {return stores.map(StoreResponse::from);}

        Map<UUID, Instant> updates = lastPriceUpdates(stores.stream().map(Store::getId).toList());

        return stores.map(store -> StoreResponse.from(store, updates.get(store.getId())));
    }

    public List<StoreResponse> findAllActiveStores(UUID cityId, int maximumStores) {
        locationService.requireCity(cityId);
        PageRequest request = PageRequest.of(0, maximumStores, Sort.by("name", "id"));
        Page<Store> page = storeRepository.findPricedActiveStoresServing(cityId, request);

        if (page.getTotalElements() > maximumStores) {
            throw new ApiException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "A cidade possui mais lojas elegíveis que o limite seguro para uma recomendação completa.");
        }

        return page.getContent().stream().map(StoreResponse::from).toList();
    }

    public List<StoreResponse> selectComparisonStores(UUID cityId, List<UUID> selectedIds, int maximumStores) {
        List<StoreResponse> available = findAllActiveStores(cityId, maximumStores);

        if (selectedIds == null || selectedIds.isEmpty()) {return available;}

        var selected = new HashSet<>(selectedIds);
        List<StoreResponse> filtered = available.stream().filter(store -> selected.contains(store.id())).toList();

        return filtered.isEmpty() ? available : filtered;
    }

    public Store requireStore(UUID storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loja não encontrada"));
    }

    public Store requireActiveStore(UUID storeId) {
        Store store = requireStore(storeId);

        if (!store.isActive()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "Este mercado não faz mais parte do Gomo.");
        }

        return store;
    }
}
