package br.com.supermercados.prices.seo;

import java.util.UUID;

import br.com.supermercados.prices.catalog.CatalogItemDetailResponse;
import br.com.supermercados.prices.common.PageResponse;
import br.com.supermercados.prices.deal.DealsResponse;
import br.com.supermercados.prices.location.CityResponse;
import br.com.supermercados.prices.store.StoreResponse;

record ServerState(
        PageResponse<CityResponse> cities,
        PageResponse<StoreResponse> stores,
        CatalogItemState catalogItem,
        DealsState deals) {

    static ServerState withCatalogItem(PublicReferences references, UUID itemId, CatalogItemDetailResponse detail) {
        return new ServerState(
            references.cities(),
            references.stores(),
            new CatalogItemState(itemId, references.defaultCityId(), detail),
            null);
    }

    static ServerState withDeals(PublicReferences references, DealsResponse deals) {
        return new ServerState(
            references.cities(),
            references.stores(),
            null,
            new DealsState(references.defaultCityId(), deals));
    }

    record CatalogItemState(UUID itemId, UUID cityId, CatalogItemDetailResponse detail) {}

    record DealsState(UUID cityId, DealsResponse page) {}
}
