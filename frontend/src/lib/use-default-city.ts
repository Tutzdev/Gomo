import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { catalogApi, preferenceApi } from "@/services/gomo-api";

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
  const markets = stores.data?.content ?? [];
  const market = markets.find((store) => store.priceStatus === "CURRENT") ?? markets[0];
  return preferences.data?.preferredCityId || market?.cityId || "";
}
