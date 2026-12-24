import { useMemo } from "react";
import { pricedStores } from "@/lib/city-deals";
import { useAllStores, useChains, useCities } from "@/lib/reference-data";

export type CityMarkets = {
  id: string;
  name: string;
  chains: { id: string; name: string }[];
  storeCount: number;
};

export function useCityMarkets(): CityMarkets[] {
  const stores = useAllStores();
  const cities = useCities();
  const chains = useChains();

  return useMemo(() => {
    const chainNames = new Map((chains.data?.content ?? []).map((chain) => [chain.id, chain.name]));
    const result = new Map<string, CityMarkets>();
    for (const store of pricedStores(stores.data?.content ?? [])) {
      const chainName = chainNames.get(store.supermarketChainId);
      const cityName = cities.data?.content.find((item) => item.id === store.cityId)?.name;
      if (!store.active || !chainName || !cityName) continue;
      const entry = result.get(store.cityId) ?? { id: store.cityId, name: cityName, chains: [], storeCount: 0 };
      entry.storeCount += 1;
      if (!entry.chains.some((chain) => chain.id === store.supermarketChainId)) {
        entry.chains.push({ id: store.supermarketChainId, name: chainName });
      }
      result.set(store.cityId, entry);
    }
    return [...result.values()].sort((a, b) => b.chains.length - a.chains.length || a.name.localeCompare(b.name, "pt-BR"));
  }, [stores.data, cities.data, chains.data]);
}

export function joinNames(names: string[]) {
  if (names.length < 2) return names.join("");
  return `${names.slice(0, -1).join(", ")} e ${names.at(-1)}`;
}
