package br.com.supermercados.prices.store;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StoreRepository extends JpaRepository<Store, UUID> {

    String SERVES_CITY = """
            s.cityId = :cityId
            or s.id in (select d.id.storeId from StoreDelivery d where d.id.cityId = :cityId)
            """;

    Page<Store> findByActiveTrue(Pageable pageable);

    @Query("select s from Store s where s.active and (" + SERVES_CITY + ")")
    Page<Store> findActiveStoresServing(UUID cityId, Pageable pageable);

    @Query("""
            select s from Store s where s.active
            and exists (select 1 from PriceRecord r where r.storeId = s.id)
            and (""" + SERVES_CITY + ")")
    Page<Store> findPricedActiveStoresServing(UUID cityId, Pageable pageable);

    Optional<Store> findBySourceIdAndSourceReference(UUID sourceId, String sourceReference);
}
