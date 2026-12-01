import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { useDefaultCityId } from "@/lib/use-default-city";
import { catalogApi } from "@/services/gomo-api";

const CANDIDATE_ITEMS = 100;

export function useLandingCatalog() {
  const { user } = useAuth();
  const cityId = useDefaultCityId({ signedIn: Boolean(user) });
  const catalog = useQuery({
    queryKey: ["landing-catalog", cityId],
    queryFn: () => catalogApi.catalogItems({ cityId, size: CANDIDATE_ITEMS }),
    enabled: Boolean(cityId),
    staleTime: 10 * 60 * 1000,
  });
  return { cityId, catalog };
}
