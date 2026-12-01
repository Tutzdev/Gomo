import { useQuery } from "@tanstack/react-query";
import { catalogApi } from "@/services/gomo-api";
import type { CatalogItem, CatalogItemDetail } from "@/types/api";
import { useLandingCatalog } from "./use-landing-catalog";

const MIN_PRICED_STORES = 5;
const PRODUCT_OPTIONS = 5;
const MAX_NAME_LENGTH = 26;
const MAX_GAP_RATIO = 2;

const EVERYDAY_WORDS = [
  "arroz", "feijao", "cafe", "acucar", "oleo", "leite", "manteiga", "margarina", "macarrao", "farinha",
  "coca-cola", "guarana", "refrigerante", "cerveja", "sabao", "detergente", "amaciante", "papel higienico",
  "creme dental", "achocolatado", "maionese", "biscoito", "queijo", "presunto", "ovos", "frango",
];

interface HeroOffer {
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
  cityName: string;
  lowest: number;
  highest: number;
  lowestStore: string;
  pricedStores: number;
  offers: HeroOffer[];
  lockedStores: number;
  collectedAt: Date | null;
  live: boolean;
}

/*
 * O exemplo de quando a API não responde: preços reais da Coca-Cola 2 L coletados em 05/10/2026.
 * Ao atualizar, troque os números aqui e a data em FALLBACK_COLLECTED_ON.
 */
export const FALLBACK_COLLECTED_ON = "5/10";

const fallbackOffers: HeroOffer[] = [
  { store: "Hortifruti Aterrado", price: 10.49 },
  { store: "Pérola Água Limpa", price: 10.79 },
  { store: "Spani Volta Redonda", price: 11.5 },
  { store: "Ville Sessenta", price: 11.9 },
  { store: "Nagumo Ponte Alta", price: 12.59 },
  { store: "Royal Retiro", price: 12.79 },
  { store: "Bramil Santo Agostinho", price: 13.69 },
];

const fallback: HeroComparison = {
  products: [{ id: "exemplo", name: "Coca-Cola 2 L" }],
  product: { id: "exemplo", name: "Coca-Cola 2 L" },
  cityName: "Volta Redonda",
  lowest: fallbackOffers[0].price,
  highest: fallbackOffers.at(-1)!.price,
  lowestStore: fallbackOffers[0].store,
  pricedStores: fallbackOffers.length,
  offers: fallbackOffers,
  lockedStores: 0,
  collectedAt: null,
  live: false,
};

export function useHeroComparison(selectedId: string | null): HeroComparison {
  const { cityId, catalog } = useLandingCatalog();
  const cities = useQuery({
    queryKey: ["cities", "public"],
    queryFn: () => catalogApi.cities(undefined, 0, 100),
    staleTime: 10 * 60 * 1000,
  });

  const products = heroProducts(catalog.data?.content ?? []);
  const selected = products.find((item) => item.id === selectedId) ?? products[0];

  const detail = useQuery({
    queryKey: ["public-catalog-item", selected?.id, cityId],
    queryFn: () => catalogApi.publicCatalogItem(selected!.id, cityId),
    enabled: Boolean(selected && cityId),
    staleTime: 10 * 60 * 1000,
    placeholderData: (previous) => previous,
  });

  const product = products.find((item) => item.id === detail.data?.item.id);
  const offers = detail.data ? toOffers(detail.data) : [];
  if (!product || offers.length < 2) return fallback;

  const collectedAt = product.pricesCollectedAt;
  return {
    products: products.map(({ id, name }) => ({ id, name: displayName(name) })),
    product: { id: product.id, name: displayName(product.name) },
    cityName: cities.data?.content.find((city) => city.id === cityId)?.name ?? fallback.cityName,
    lowest: product.lowestPrice!,
    highest: product.highestPrice!,
    lowestStore: product.lowestPriceStore ?? offers[0].store,
    pricedStores: product.pricedStores,
    offers,
    lockedStores: detail.data?.access.lockedStores ?? 0,
    collectedAt: collectedAt ? new Date(collectedAt) : null,
    live: true,
  };
}

function heroProducts(items: CatalogItem[]) {
  const candidates = items
    .filter(
      (item) =>
        item.lowestPrice !== null &&
        item.highestPrice !== null &&
        item.highestPrice > item.lowestPrice &&
        item.highestPrice / item.lowestPrice <= MAX_GAP_RATIO &&
        item.pricedStores >= MIN_PRICED_STORES &&
        item.name.length <= MAX_NAME_LENGTH,
    )
    .sort((a, b) => b.highestPrice! / b.lowestPrice! - a.highestPrice! / a.lowestPrice!);
  const everyday = candidates.filter(isEveryday);
  return [...everyday, ...candidates.filter((item) => !isEveryday(item))].slice(0, PRODUCT_OPTIONS);
}

function isEveryday(item: CatalogItem) {
  const name = ` ${normalize(item.name)}`;
  return EVERYDAY_WORDS.some((word) => name.includes(` ${word}`));
}

function displayName(name: string) {
  return name.replace(/[`´']/g, "’");
}

function normalize(text: string) {
  return text.normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase();
}

function toOffers(detail: CatalogItemDetail): HeroOffer[] {
  return detail.offers
    .flatMap((offer) =>
      offer.price.status === "KNOWN" && offer.price.unitPrice !== null
        ? [{ store: offer.storeName, price: offer.price.unitPrice }]
        : [],
    )
    .sort((a, b) => a.price - b.price);
}
