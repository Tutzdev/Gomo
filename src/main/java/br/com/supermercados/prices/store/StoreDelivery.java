package br.com.supermercados.prices.store;

import java.util.UUID;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Immutable
@Table(name = "store_deliveries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoreDelivery {

    @EmbeddedId
    private Id id;

    private String deliveryDays;

    @Embeddable
    public record Id(UUID storeId, UUID cityId) {}
}
