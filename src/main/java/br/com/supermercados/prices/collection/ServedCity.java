package br.com.supermercados.prices.collection;

import java.util.UUID;

public record ServedCity(
        UUID id,
        String name,
        String stateName,
        String stateCode) {

    public static final ServedCity VOLTA_REDONDA = new ServedCity(
        UUID.fromString("5c4cb935-52e1-4bf8-8d17-902dc0837c66"),
        "Volta Redonda",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity BARRA_MANSA = new ServedCity(
        UUID.fromString("2f6cba12-af5c-4af6-96a6-da7184148f88"),
        "Barra Mansa",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity RESENDE = new ServedCity(
        UUID.fromString("f9696e39-5c19-4211-8240-455d4ab1622c"),
        "Resende",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity BARRA_DO_PIRAI = new ServedCity(
        UUID.fromString("d7ee4f7b-d04a-4f6e-9aa9-cdf2e513e0a5"),
        "Barra do Piraí",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity VALENCA = new ServedCity(
        UUID.fromString("b403a20b-8a51-4afa-890d-444141317fd5"),
        "Valença",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity QUATIS = new ServedCity(
        UUID.fromString("69e0a5d0-5a8b-498a-9844-ed8b71468d7f"),
        "Quatis",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity PIRAI = new ServedCity(
        UUID.fromString("f8d4d53a-385c-44a1-99b9-e880c85f4199"),
        "Piraí",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity RIO_DE_JANEIRO = new ServedCity(
        UUID.fromString("623614c4-674b-4e6d-a252-2eafbd98be97"),
        "Rio de Janeiro",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity DUQUE_DE_CAXIAS = new ServedCity(
        UUID.fromString("3b0f6a52-7c1e-4d3a-9d58-61f2c4a7e910"),
        "Duque de Caxias",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity NOVA_IGUACU = new ServedCity(
        UUID.fromString("a94d2e17-58b6-4f0c-8e23-7d15b09c36fa"),
        "Nova Iguaçu",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity NITEROI = new ServedCity(
        UUID.fromString("6e1c7b84-03af-4d59-b2c6-95f8ad107e43"),
        "Niterói",
        "Rio de Janeiro",
        "RJ");

    public static final ServedCity SAO_GONCALO = new ServedCity(
        UUID.fromString("d27f4a90-61be-4c38-97d5-1ab3c8e6045f"),
        "São Gonçalo",
        "Rio de Janeiro",
        "RJ");

    public String label() {
        return name + "/" + stateCode;
    }
}
