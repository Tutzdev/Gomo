package br.com.supermercados.prices.store;

import java.util.UUID;

public record StoreDeliveryResponse(UUID cityId, String deliveryDays) {

    static StoreDeliveryResponse from(StoreDelivery delivery) {
        return new StoreDeliveryResponse(delivery.getId().cityId(), delivery.getDeliveryDays());
    }
}
