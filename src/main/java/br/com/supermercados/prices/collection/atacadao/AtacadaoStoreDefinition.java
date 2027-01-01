package br.com.supermercados.prices.collection.atacadao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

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
        ServedCity city,
        String publishedCity,
        Set<String> skippedDepartments) {

    static final String DIRECTORY_SOURCE_CODE = "atacadao_reviewed_flyers";

    private static final Set<String> NON_GROCERY_DEPARTMENTS = Set.of(
        "/automotivo",
        "/eletronicos-e-eletroportateis",
        "/esporte-e-lazer",
        "/jardinagem",
        "/papelaria",
        "/vestuario");

    static final AtacadaoStoreDefinition SAO_GERALDO = new AtacadaoStoreDefinition(
        "atacadao_sao_geraldo_online",
        "Atacadão São Geraldo",
        815,
        "volta-redonda-sao-geraldo",
        "27253-005",
        "Rodovia dos Metalúrgicos, 1085 - São Geraldo",
        new BigDecimal("-22.521388"),
        new BigDecimal("-44.080095"),
        ServedCity.VOLTA_REDONDA,
        Set.of());

    static final AtacadaoStoreDefinition RESENDE = new AtacadaoStoreDefinition(
        "atacadao_resende_online",
        "Atacadão Resende",
        207,
        "resende",
        "27525-598",
        "Av. Francisco Fortes Filho, 5 - Jardim Aliança",
        new BigDecimal("-22.474132"),
        new BigDecimal("-44.507832"),
        ServedCity.RESENDE,
        Set.of());

    static final AtacadaoStoreDefinition BENFICA = new AtacadaoStoreDefinition(
        "atacadao_benfica_online",
        "Atacadão Benfica",
        249,
        "benfica",
        "20930-040",
        "Avenida Brasil, 3702 - Manguinhos",
        new BigDecimal("-22.880128"),
        new BigDecimal("-43.239041"),
        ServedCity.RIO_DE_JANEIRO,
        NON_GROCERY_DEPARTMENTS);

    static final AtacadaoStoreDefinition DUQUE_DE_CAXIAS = new AtacadaoStoreDefinition(
        "atacadao_duque_de_caxias_online",
        "Atacadão Duque de Caxias",
        174,
        "duque-de-caxias",
        "25230-005",
        "Rodovia Washington Luiz, 12139 - Vila Actura",
        new BigDecimal("-22.697500"),
        new BigDecimal("-43.290340"),
        ServedCity.DUQUE_DE_CAXIAS,
        NON_GROCERY_DEPARTMENTS);

    static final AtacadaoStoreDefinition MARIA_DA_LUZ = new AtacadaoStoreDefinition(
        "atacadao_maria_da_luz_online",
        "Atacadão Nova Iguaçu Maria da Luz",
        67,
        "nova-iguacu-maria-luz",
        "26220-110",
        "Rua Alan Kardec, 464 - Maria da Luz",
        new BigDecimal("-22.757560"),
        new BigDecimal("-43.431411"),
        ServedCity.NOVA_IGUACU,
        NON_GROCERY_DEPARTMENTS);

    static final AtacadaoStoreDefinition COMENDADOR_SOARES = new AtacadaoStoreDefinition(
        "atacadao_comendador_soares_online",
        "Atacadão Nova Iguaçu Comendador Soares",
        291,
        "nova-iguacu-comendador-soares",
        "26030-003",
        "Rodovia Presidente Dutra, Km 185 - Comendador Soares",
        new BigDecimal("-22.736992"),
        new BigDecimal("-43.480166"),
        ServedCity.NOVA_IGUACU,
        NON_GROCERY_DEPARTMENTS);

    static final AtacadaoStoreDefinition SAO_GONCALO = new AtacadaoStoreDefinition(
        "atacadao_sao_goncalo_online",
        "Atacadão São Gonçalo",
        681,
        "manilha",
        "24425-005",
        "Rua Oliveira Botelho, 349 - Neves",
        new BigDecimal("-22.852642"),
        new BigDecimal("-43.100653"),
        ServedCity.SAO_GONCALO,
        "RIO DE JANEIRO",
        NON_GROCERY_DEPARTMENTS);

    static final List<AtacadaoStoreDefinition> STORES = List.of(
        SAO_GERALDO,
        RESENDE,
        BENFICA,
        DUQUE_DE_CAXIAS,
        MARIA_DA_LUZ,
        COMENDADOR_SOARES,
        SAO_GONCALO);

    private static final String CHAIN_NAME = "Atacadão";
    private static final String CHAIN_REFERENCE = "atacadao:chain";
    private static final String WEBSITE = "https://www.atacadao.com.br";

    AtacadaoStoreDefinition(
        String code,
        String name,
        int storeNumber,
        String slug,
        String postalCode,
        String streetAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        ServedCity city,
        Set<String> skippedDepartments) {

        this(
            code,
            name,
            storeNumber,
            slug,
            postalCode,
            streetAddress,
            latitude,
            longitude,
            city,
            city.name(),
            skippedDepartments);
    }

    String seller() {
        return "atacadaobr" + storeNumber;
    }

    String storeReference() {
        return "atacadao:store:" + storeNumber;
    }

    String postalCodeDigits() {
        return postalCode.replace("-", "");
    }

    boolean collects(String departmentPath) {
        return !skippedDepartments.contains(departmentPath);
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
