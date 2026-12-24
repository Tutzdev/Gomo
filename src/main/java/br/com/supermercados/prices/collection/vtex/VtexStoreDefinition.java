package br.com.supermercados.prices.collection.vtex;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record VtexStoreDefinition(
        String code,
        String chain,
        String name,
        URI website,
        String account,
        String seller,
        String pickupPoint,
        String postalCode,
        String streetNumber,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        ServedCity city,
        List<String> departments) {

    String postalCodeDigits() {
        return postalCode.replace("-", "");
    }

    CollectedStore store() {
        return new CollectedStore(
            name,
            address + " - " + city.label(),
            latitude,
            longitude,
            true);
    }

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            chain,
            name,
            account + "_online",
            "E-commerce público " + chain,
            website.toString(),
            Instant.parse("2026-12-24T04:00:00Z"),
            chain,
            account + ":chain",
            account + ":store:" + seller,
            city.id());
    }
}
