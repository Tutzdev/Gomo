import { slugOf } from "@/lib/slug";
import type { City, Store } from "@/types/api";

export function cityDealsPath(cityName: string) {
  return `/ofertas/${slugOf(cityName)}`;
}

export function cityFromSlug(cities: City[], slug: string) {
  return cities.find((city) => slugOf(city.name) === slug) ?? null;
}

export function citiesWithPrices(cities: City[], stores: Store[]) {
  const priced = new Set(pricedStores(stores).map((store) => store.cityId));

  return cities.filter((city) => priced.has(city.id));
}

export function pricedStoreNames(stores: Store[], cityId: string) {
  return pricedStores(stores)
    .filter((store) => store.cityId === cityId)
    .map((store) => store.name);
}

export function pricedStores(stores: Store[]) {
  return stores.filter((store) => store.priceStatus === "CURRENT");
}
