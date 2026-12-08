import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@/features/auth/auth-context";
import { useDefaultCityId } from "@/lib/use-default-city";
import { basicItemApi, catalogApi } from "@/services/gomo-api";

const VISIBLE_STORES = 3;

export interface HeroOffer {
  store: string;
  price: number;
}

export interface HeroProduct {
  id: string;
  name: string;
}

export interface HeroComparison {
  products: HeroProduct[];
  product: HeroProduct;
  offers: HeroOffer[];
  lowest: number;
  highest: number;
}

interface HeroSource extends HeroProduct {
  catalogName?: string;
  basicItem?: string;
  fallback: HeroOffer[];
}

const SOURCES: HeroSource[] = [
  {
    id: "coca-cola",
    name: "Coca-Cola 2 L",
    catalogName: "Coca-Cola 2 L",
    fallback: [
      { store: "Hortifruti Aterrado", price: 10.49 },
      { store: "Ville Sessenta", price: 11.9 },
      { store: "Bramil Santo Agostinho", price: 13.69 },
    ],
  },
  {
    id: "arroz",
    name: "Arroz 5 kg",
    basicItem: "arroz-branco",
    fallback: [
      { store: "Nagumo Ponte Alta", price: 20.7 },
      { store: "Ville Sessenta", price: 20.89 },
      { store: "Atacadão São Geraldo", price: 21.9 },
    ],
  },
  {
    id: "feijao",
    name: "Feijão 1 kg",
    basicItem: "feijao-carioca",
    fallback: [
      { store: "Atacadão São Geraldo", price: 4.49 },
      { store: "Nagumo Ponte Alta", price: 7.45 },
      { store: "Ville Sessenta", price: 10.99 },
    ],
  },
];

export const HERO_PRODUCTS: HeroProduct[] = SOURCES.map(({ id, name }) => ({ id, name }));

export function useHeroComparison(selectedId: string | null): HeroComparison {
  const { user } = useAuth();
  const cityId = useDefaultCityId({ signedIn: Boolean(user) });
  const source = SOURCES.find((item) => item.id === selectedId) ?? SOURCES[0];

  const offers = useQuery({
    queryKey: ["hero-offers", source.id, cityId],
    queryFn: () => loadOffers(source, cityId),
    enabled: Boolean(cityId),
    staleTime: 10 * 60 * 1000,
    retry: false,
  });

  const loaded = offers.data ?? [];
  const rows = heroRows(loaded.length >= 2 ? loaded : source.fallback);
  const prices = rows.map((row) => row.price);

  return {
    products: HERO_PRODUCTS,
    product: { id: source.id, name: source.name },
    offers: rows,
    lowest: Math.min(...prices),
    highest: Math.max(...prices),
  };
}

export function heroRows(offers: HeroOffer[]) {
  const sorted = [...offers].sort((a, b) => a.price - b.price);

  if (sorted.length <= VISIBLE_STORES) {
    return sorted;
  }

  return [sorted[0], sorted[Math.floor(sorted.length / 2)], sorted.at(-1)!];
}

async function loadOffers(source: HeroSource, cityId: string): Promise<HeroOffer[]> {
  if (source.basicItem) {
    const comparison = await basicItemApi.compare(source.basicItem, cityId);
    return comparison.offers.flatMap((offer) =>
      offer.price.unitPrice !== null ? [{ store: offer.storeName, price: offer.price.unitPrice }] : [],
    );
  }

  const found = await catalogApi.catalogItems({ query: source.catalogName, cityId, size: 10 });
  const item = found.content.find((candidate) => candidate.name === source.catalogName);

  if (!item) {
    return [];
  }

  const detail = await catalogApi.publicCatalogItem(item.id, cityId);
  return detail.offers.flatMap((offer) =>
    offer.price.status === "KNOWN" && offer.price.unitPrice !== null
      ? [{ store: offer.storeName, price: offer.price.unitPrice }]
      : [],
  );
}
