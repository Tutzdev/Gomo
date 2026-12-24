import { describe, expect, it } from "vitest";
import { citiesWithPrices, cityDealsPath, cityFromSlug, comparedStoreLabels, pricedStores } from "@/lib/city-deals";
import type { City, Store } from "@/types/api";

const PIRAI: City = { id: "c1", stateId: "rj", name: "Barra do Piraí" };
const VALENCA: City = { id: "c2", stateId: "rj", name: "Valença" };

const store = (cityId: string, name: string, priceStatus: Store["priceStatus"]) =>
  ({ cityId, name, priceStatus }) as Store;

describe("cityDealsPath", () => {
  it("usa o nome da cidade sem acentos, igual ao CityDealsPath do backend", () => {
    expect(cityDealsPath("Barra do Piraí")).toBe("/ofertas/barra-do-pirai");
    expect(cityDealsPath("Valença")).toBe("/ofertas/valenca");
  });
});

describe("cityFromSlug", () => {
  it("acha a cidade pelo endereço e devolve null quando ela não existe", () => {
    expect(cityFromSlug([PIRAI, VALENCA], "valenca")).toBe(VALENCA);
    expect(cityFromSlug([PIRAI, VALENCA], "atlantida")).toBeNull();
  });
});

describe("mercados com preço atual", () => {
  const stores = [
    store("c1", "Mercado Atual", "CURRENT"),
    store("c1", "Mercado Parado", "OUTDATED"),
    store("c2", "Mercado Parado", "OUTDATED"),
  ];

  it("deixa de fora a loja sem preço atual, que some também do carrossel da página inicial", () => {
    expect(pricedStores(stores).map((item) => item.name)).toEqual(["Mercado Atual"]);
  });

  it("só lista as cidades e os mercados que têm preço de hoje", () => {
    expect(citiesWithPrices([PIRAI, VALENCA], stores)).toEqual([PIRAI]);
    expect(comparedStoreLabels(stores, "c1", [PIRAI, VALENCA])).toEqual(["Mercado Atual"]);
  });

  it("inclui a cidade onde a loja só entrega e diz onde a loja fica", () => {
    const delivering = { ...store("c1", "Mercado Atual", "CURRENT"), deliveries: [{ cityId: "c2", deliveryDays: null }] };

    expect(citiesWithPrices([PIRAI, VALENCA], [delivering])).toEqual([PIRAI, VALENCA]);
    expect(comparedStoreLabels([delivering], "c1", [PIRAI, VALENCA])).toEqual(["Mercado Atual"]);
    expect(comparedStoreLabels([delivering], "c2", [PIRAI, VALENCA]))
      .toEqual(["Mercado Atual (fica em Barra do Piraí, entrega em Valença)"]);
  });
});
