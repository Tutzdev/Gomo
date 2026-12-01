package br.com.supermercados.prices.collection.atacadao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import br.com.supermercados.prices.collection.CollectedStore;
import br.com.supermercados.prices.collection.CollectorMetadata;
import br.com.supermercados.prices.collection.ServedCity;

record AtacadaoStoreDefinition(
        String code,
        String name,
        int storeNumber,
        String slug,
        String postalCode,
        String streetAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        ServedCity city) {

    static final String DIRECTORY_SOURCE_CODE = "atacadao_reviewed_flyers";

    static final AtacadaoStoreDefinition SAO_GERALDO = new AtacadaoStoreDefinition(
        "atacadao_sao_geraldo_online",
        "Atacadão São Geraldo",
        815,
        "volta-redonda-sao-geraldo",
        "27253-005",
        "Rodovia dos Metalúrgicos, 1085 - São Geraldo",
        new BigDecimal("-22.521388"),
        new BigDecimal("-44.080095"),
        ServedCity.VOLTA_REDONDA);

    static final AtacadaoStoreDefinition RESENDE = new AtacadaoStoreDefinition(
        "atacadao_resende_online",
        "Atacadão Resende",
        207,
        "resende",
        "27525-598",
        "Av. Francisco Fortes Filho, 5 - Jardim Aliança",
        new BigDecimal("-22.474132"),
        new BigDecimal("-44.507832"),
        ServedCity.RESENDE);

    static final List<AtacadaoStoreDefinition> STORES = List.of(SAO_GERALDO, RESENDE);

    private static final String CHAIN_NAME = "Atacadão";
    private static final String CHAIN_REFERENCE = "atacadao:chain";
    private static final String WEBSITE = "https://www.atacadao.com.br";

    String seller() {
        return "atacadaobr" + storeNumber;
    }

    String storeReference() {
        return "atacadao:store:" + storeNumber;
    }

    String postalCodeDigits() {
        return postalCode.replace("-", "");
    }

    CollectedStore store() {
        return new CollectedStore(
            name,
            streetAddress + " - " + city.label(),
            latitude,
            longitude,
            true);
    }

    CollectorMetadata metadata() {
        return new CollectorMetadata(
            code,
            CHAIN_NAME,
            name,
            "atacadao_online",
            "E-commerce público Atacadão",
            WEBSITE,
            Instant.parse("2026-09-20T22:33:00Z"),
            CHAIN_NAME,
            CHAIN_REFERENCE,
            storeReference(),
            city.id(),
            DIRECTORY_SOURCE_CODE);
    }

    CollectorMetadata directoryMetadata() {
        return new CollectorMetadata(
            "atacadao_store_directory",
            CHAIN_NAME,
            name,
            DIRECTORY_SOURCE_CODE,
            "Diretório oficial de lojas Atacadão",
            WEBSITE,
            Instant.parse("2026-09-19T00:20:00Z"),
            CHAIN_NAME,
            CHAIN_REFERENCE,
            storeReference(),
            city.id());
    }
}
