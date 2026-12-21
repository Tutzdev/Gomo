import type { QueryClient } from "@tanstack/react-query";
import {
  ALL_STORES_QUERY_KEY,
  CITIES_QUERY_KEY,
  firstDealsPageQueryKey,
  publicCatalogItemQueryKey,
} from "@/lib/public-query-keys";
import type { CatalogItemDetail, City, DealsPage, PageResponse, Store } from "@/types/api";

export const SERVER_STATE_ELEMENT_ID = "gomo-state";

export interface ServerState {
  cities?: PageResponse<City>;
  stores?: PageResponse<Store>;
  catalogItem?: { itemId: string; cityId: string; detail: CatalogItemDetail };
  deals?: { cityId: string; page: DealsPage };
}

export function seedServerState(client: QueryClient) {
  const state = takeServerState();

  if (!state) {return;}

  if (state.cities) {client.setQueryData(CITIES_QUERY_KEY, state.cities);}

  if (state.stores) {client.setQueryData(ALL_STORES_QUERY_KEY, state.stores);}

  if (state.catalogItem) {
    const { itemId, cityId, detail } = state.catalogItem;
    client.setQueryData(publicCatalogItemQueryKey(itemId, cityId), detail);
  }

  if (state.deals) {client.setQueryData(firstDealsPageQueryKey(state.deals.cityId), state.deals.page);}
}

function takeServerState(): ServerState | null {
  if (typeof document === "undefined") {return null;}

  const element = document.getElementById(SERVER_STATE_ELEMENT_ID);

  if (!element?.textContent) {return null;}

  element.remove();

  try {
    return JSON.parse(element.textContent) as ServerState;
  } catch {
    return null;
  }
}
