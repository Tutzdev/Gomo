import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { catalogApi, preferenceApi } from "@/services/gomo-api";
import type { Store } from "@/types/api";

export function useDefaultCityId({ signedIn }: { signedIn?: boolean } = {}): string {
  const { user } = useAuth();
  const preferences = useQuery({
    queryKey: ["preferences"],
    queryFn: preferenceApi.get,
    retry: false,
    enabled: signedIn ?? Boolean(user),
  });
  const stores = useQuery({
    queryKey: ["stores", "default-city"],
    queryFn: () => catalogApi.stores(undefined, 0, 100),
    staleTime: 10 * 60 * 1000,
  });
  return preferences.data?.preferredCityId || busiestCityId(stores.data?.content ?? []);
}

export function busiestCityId(stores: Pick<Store, "cityId" | "priceStatus">[]) {
  const current = new Map<string, number>();

  for (const store of stores) {
    if (store.priceStatus === "CURRENT") {
      current.set(store.cityId, (current.get(store.cityId) ?? 0) + 1);
    }
  }

  const [busiest] = [...current].sort((a, b) => b[1] - a[1]);
  return busiest?.[0] ?? stores[0]?.cityId ?? "";
}
