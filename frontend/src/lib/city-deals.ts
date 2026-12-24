import { slugOf } from "@/lib/slug";
import { deliveryNote, servesCity } from "@/lib/store-delivery";
import type { City, Store } from "@/types/api";

export function cityDealsPath(cityName: string) {
  return `/ofertas/${slugOf(cityName)}`;
}

export function cityFromSlug(cities: City[], slug: string) {
  return cities.find((city) => slugOf(city.name) === slug) ?? null;
}

export function citiesWithPrices(cities: City[], stores: Store[]) {
  const priced = pricedStores(stores);

  return cities.filter((city) => priced.some((store) => servesCity(store, city.id)));
}

export function pricedStoresInCity(stores: Store[], cityId: string) {
  return pricedStores(stores).filter((store) => servesCity(store, cityId));
}

export function comparedStoreLabels(stores: Store[], cityId: string, cities: City[]) {
  return pricedStoresInCity(stores, cityId).map((store) => {
    const note = deliveryNote(store, cityId, cities);

    return note ? `${store.name} (${note.charAt(0).toLowerCase()}${note.slice(1)})` : store.name;
  });
}

export function pricedStores(stores: Store[]) {
  return stores.filter((store) => store.priceStatus === "CURRENT");
}
