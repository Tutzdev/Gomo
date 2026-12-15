import { useQuery } from "@tanstack/react-query";
import { catalogApi } from "@/services/gomo-api";

const REFERENCE_STALE_TIME = 10 * 60 * 1000;

export function useCities() {
  return useQuery({
    queryKey: ["cities"],
    queryFn: () => catalogApi.cities(undefined, 0, 100),
    staleTime: REFERENCE_STALE_TIME,
  });
}

export function useAllStores() {
  return useQuery({
    queryKey: ["stores", "all"],
    queryFn: () => catalogApi.stores(undefined, 0, 100),
    staleTime: REFERENCE_STALE_TIME,
  });
}

export function useChains() {
  return useQuery({
    queryKey: ["chains"],
    queryFn: () => catalogApi.chains(),
    staleTime: REFERENCE_STALE_TIME,
  });
}
