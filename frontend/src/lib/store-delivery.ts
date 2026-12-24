import { inCityPhrase } from "@/lib/city-phrase";
import type { City, Store } from "@/types/api";

export type DeliveringStore = Pick<Store, "cityId" | "deliveries">;

export const DELIVERY_FEE_NOTE = "Confira a taxa e o pedido mínimo da entrega no site da loja.";

export function servesCity(store: DeliveringStore, cityId: string) {
  return store.cityId === cityId || deliversFromAnotherCity(store, cityId);
}

export function deliversFromAnotherCity(store: DeliveringStore, cityId: string) {
  return store.cityId !== cityId && deliveryTo(store, cityId) !== undefined;
}

export function deliveryDays(store: DeliveringStore, cityId: string) {
  return deliveryTo(store, cityId)?.deliveryDays ?? null;
}

export function deliveryNote(store: DeliveringStore, cityId: string, cities: City[]) {
  if (!deliversFromAnotherCity(store, cityId)) {return null;}

  const origin = cities.find((city) => city.id === store.cityId);
  const destination = cities.find((city) => city.id === cityId);

  if (!origin || !destination) {return null;}

  return `Fica${inCityPhrase(origin.name)}, entrega${inCityPhrase(destination.name)}`;
}

export function servedOnlyByDelivery(stores: DeliveringStore[], cityId: string) {
  const serving = stores.filter((store) => servesCity(store, cityId));

  return serving.length > 0 && serving.every((store) => deliversFromAnotherCity(store, cityId));
}

function deliveryTo(store: DeliveringStore, cityId: string) {
  return store.deliveries?.find((delivery) => delivery.cityId === cityId);
}
