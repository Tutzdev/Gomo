import { useQuery } from "@tanstack/react-query";
import { ALL_STORES_QUERY_KEY, CITIES_QUERY_KEY } from "@/lib/public-query-keys";
import { servedOnlyByDelivery } from "@/lib/store-delivery";
import { catalogApi } from "@/services/gomo-api";

const REFERENCE_STALE_TIME = 10 * 60 * 1000;

export function useCities() {
  return useQuery({
    queryKey: CITIES_QUERY_KEY,
    queryFn: () => catalogApi.cities(undefined, 0, 100),
    staleTime: REFERENCE_STALE_TIME,
  });
}

export function useAllStores() {
  return useQuery({
    queryKey: ALL_STORES_QUERY_KEY,
    queryFn: () => catalogApi.stores(undefined, 0, 100),
    staleTime: REFERENCE_STALE_TIME,
  });
}

export function useServedOnlyByDelivery(cityId: string) {
  const stores = useAllStores();

  return servedOnlyByDelivery(stores.data?.content ?? [], cityId);
}

export function useChains() {
  return useQuery({
    queryKey: ["chains"],
    queryFn: () => catalogApi.chains(),
    staleTime: REFERENCE_STALE_TIME,
  });
}
