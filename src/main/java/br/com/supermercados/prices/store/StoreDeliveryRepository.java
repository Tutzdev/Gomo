package br.com.supermercados.prices.store;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface StoreDeliveryRepository extends Repository<StoreDelivery, StoreDelivery.Id> {

    @Query("select d from StoreDelivery d where d.id.storeId in :storeIds order by d.id.cityId")
    List<StoreDelivery> findByStores(Collection<UUID> storeIds);
}
