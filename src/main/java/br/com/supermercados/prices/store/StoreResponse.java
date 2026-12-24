package br.com.supermercados.prices.store;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public record StoreResponse(
        UUID id,
        UUID supermarketChainId,
        UUID cityId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean active,
        UUID sourceId,
        String sourceReference,
        Instant collectedAt,
        Instant updatedAt,
        Instant lastPriceCollectedAt,
        String priceSourceNote,
        StorePriceStatus priceStatus,
        List<StoreDeliveryResponse> deliveries) {

    public StoreResponse {
        deliveries = List.copyOf(deliveries);
    }

    public StoreResponse(
        UUID id,
        UUID supermarketChainId,
        UUID cityId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean active,
        UUID sourceId,
        String sourceReference,
        Instant collectedAt,
        Instant updatedAt,
        Instant lastPriceCollectedAt) {

        this(
            id,
            supermarketChainId,
            cityId,
            name,
            address,
            latitude,
            longitude,
            active,
            sourceId,
            sourceReference,
            collectedAt,
            updatedAt,
            lastPriceCollectedAt,
            null,
            null,
            List.of());
    }

    public Stream<UUID> servedCityIds() {
        return Stream.concat(Stream.of(cityId), deliveries.stream().map(StoreDeliveryResponse::cityId));
    }

    public boolean serves(UUID servedCityId) {
        return servedCityIds().anyMatch(servedCityId::equals);
    }

    public static StoreResponse from(Store store) {
        return from(store, null);
    }

    public static StoreResponse from(Store store, Instant lastPriceCollectedAt) {
        return from(
            store,
            lastPriceCollectedAt,
            null,
            List.of());
    }

    public static StoreResponse from(
        Store store,
        Instant lastPriceCollectedAt,
        StorePriceStatus priceStatus,
        List<StoreDeliveryResponse> deliveries) {

        return new StoreResponse(
            store.getId(),
            store.getSupermarketChainId(),
            store.getCityId(),
            store.getName(),
            store.getAddress(),
            store.getLatitude(),
            store.getLongitude(),
            store.isActive(),
            store.getSourceId(),
            store.getSourceReference(),
            store.getCollectedAt(),
            store.getUpdatedAt(),
            lastPriceCollectedAt,
            store.getPriceSourceNote(),
            priceStatus,
            deliveries);
    }
}
