import type { PriceRange } from "@/features/catalog/price-range";

export interface DealsQuery {
  cityId: string;
  storeId: string;
  category: string;
  query: string;
  range: PriceRange;
  onlyMyLists: boolean;
  page: number;
}

export const CITIES_QUERY_KEY = ["cities"] as const;

export const ALL_STORES_QUERY_KEY = ["stores", "all"] as const;

export const publicCatalogItemQueryKey = (itemId: string | null, cityId: string) =>
  ["public-catalog-item", itemId, cityId] as const;

export const dealsQueryKey = ({ cityId, storeId, category, query, range, onlyMyLists, page }: DealsQuery) =>
  ["deals", cityId, storeId, category, query, range, onlyMyLists, page] as const;

export const firstDealsPageQueryKey = (cityId: string) =>
  dealsQueryKey({
    cityId,
    storeId: "",
    category: "",
    query: "",
    range: {},
    onlyMyLists: false,
    page: 0,
  });
