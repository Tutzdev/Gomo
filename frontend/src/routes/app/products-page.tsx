import { keepPreviousData, useQuery, useQueryClient } from "@tanstack/react-query";
import { Search, SlidersHorizontal, Store } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { EmptyState, ErrorState, SkeletonRows } from "@/components/ui/feedback";
import { SelectField } from "@/components/ui/form-field";
import { NativeButton } from "@/components/ui/native-button";
import {
  PageHeading,
  Pagination,
} from "@/components/page/page-elements";
import { BasicItemSuggestions } from "@/features/basic-items/basic-item-suggestions";
import { AddToList } from "@/features/catalog/add-to-list";
import { otherStoresLabel } from "@/features/catalog/catalog-card-text";
import { CatalogItemThumbnail } from "@/features/catalog/catalog-item-picker";
import { ComparisonStoreFilter } from "@/features/catalog/comparison-store-filter";
import { PriceRangeFilter } from "@/features/catalog/price-range-filter";
import { usePriceRange } from "@/features/catalog/use-price-range";
import { unitPriceFromSize } from "@/features/catalog/unit-price";
import { queryString } from "@/lib/api";
import { formatCurrency, formatUpdatedAt } from "@/lib/brand";
import { CityDeliveryNotes } from "@/features/catalog/store-delivery-note";
import { catalogApi } from "@/services/gomo-api";
import type { CatalogItem } from "@/types/api";
import { useDefaultCityId } from "@/lib/use-default-city";
import { useScrollToTopOnChange } from "@/lib/use-scroll-to-top";
import { useCities } from "@/lib/reference-data";

const PAGE_SIZE = 24;
const CATALOG_STALE_TIME = 2 * 60 * 1000;

export function ProductsPage() {
  const [searchParams] = useSearchParams();
  const initialQuery = searchParams.get("q")?.trim() ?? "";
  const [storeIds, setStoreIds] = useState<string[]>([]);
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState(initialQuery);
  const [query, setQuery] = useState(initialQuery);
  const [selectedCity, setSelectedCity] = useState("");
  const [showFilters, setShowFilters] = useState(false);
  const prices = usePriceRange();
  const { minPrice, maxPrice } = prices.range;
  useEffect(() => {
    const timer = window.setTimeout(() => setQuery(search.trim()), 300);
    return () => window.clearTimeout(timer);
  }, [search]);
  const cities = useCities();
  const defaultCityId = useDefaultCityId();
  const cityId = selectedCity || defaultCityId;
  const queryClient = useQueryClient();
  const items = useQuery({
    queryKey: ["catalog-items", "page", query, page, cityId, storeIds, minPrice, maxPrice],
    queryFn: ({ signal }) =>
      catalogApi.catalogItems({ query, page, size: PAGE_SIZE, cityId, storeIds, minPrice, maxPrice }, signal),
    enabled: !cities.isPending,
    staleTime: CATALOG_STALE_TIME,
    placeholderData: keepPreviousData,
  });
  const totalPages = items.data?.totalPages ?? 0;
  useEffect(() => {
    if (items.isPlaceholderData || page + 1 >= totalPages) return;
    void queryClient.prefetchQuery({
      queryKey: ["catalog-items", "page", query, page + 1, cityId, storeIds, minPrice, maxPrice],
      queryFn: ({ signal }) =>
        catalogApi.catalogItems({ query, page: page + 1, size: PAGE_SIZE, cityId, storeIds, minPrice, maxPrice }, signal),
      staleTime: CATALOG_STALE_TIME,
    });
  }, [queryClient, items.isPlaceholderData, page, totalPages, query, cityId, storeIds, minPrice, maxPrice]);
  useScrollToTopOnChange(page);
  const waiting = items.isPending;
  const refreshing = !waiting && (items.isPlaceholderData || search.trim() !== query);

  return (
    <>
      <PageHeading
        title="Buscar preços"
        description="Digite o produto como você falaria no mercado. Cada um aparece uma vez, com o preço de todos os mercados que o vendem."
      />
      <section className="surface mb-6" aria-label="Pesquisa no catálogo">
        <div className="grid grid-cols-[minmax(0,1fr)_auto] gap-3 p-4 sm:gap-4 sm:p-5 xl:grid-cols-[1fr_16rem_auto] xl:items-end">
          <div className="col-span-2 xl:col-span-1">
            <label htmlFor="catalog-search" className="mb-2 block text-sm font-medium">
              Buscar produto
            </label>
            <div className="relative">
              <Search
                className="pointer-events-none absolute left-3 top-3.5 size-5 text-muted"
                aria-hidden
              />
              <input
                id="catalog-search"
                type="search"
                className="field-control product-search-input w-full pl-10"
                placeholder="Ex.: coca cola 2 litros, monster, leite ninho"
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value);
                  setPage(0);
                }}
                autoComplete="off"
              />
            </div>
          </div>
          <SelectField
            id="catalog-city"
            label="Cidade"
            value={cityId}
            onChange={(event) => {
              setSelectedCity(event.target.value);
              setStoreIds([]);
              setPage(0);
            }}
          >
            <option value="">Selecione a cidade</option>
            {cities.data?.content.map((city) => (
              <option key={city.id} value={city.id}>
                {city.name}
              </option>
            ))}
          </SelectField>
          <NativeButton
            variant="secondary"
            className="self-end"
            aria-expanded={showFilters}
            aria-controls="catalog-filters"
            onClick={() => setShowFilters(!showFilters)}
          >
            <SlidersHorizontal className="size-4" aria-hidden />
            <span><span className="hidden sm:inline">Escolher </span><span className="capitalize sm:normal-case">mercados</span></span>
          </NativeButton>
        </div>
        {cityId ? (
          <div className="px-4 pb-4 sm:px-5 sm:pb-5">
            <PriceRangeFilter
              id="catalog-price"
              value={prices.text}
              error={prices.error}
              onChange={(text) => {
                prices.setText(text);
                setPage(0);
              }}
            />
          </div>
        ) : null}
        {showFilters ? (
          <div id="catalog-filters" className="px-4 pb-5 sm:px-5">
            <ComparisonStoreFilter
              cityId={cityId}
              value={storeIds}
              onChange={(ids) => {
                setStoreIds(ids);
                setPage(0);
              }}
            />
          </div>
        ) : null}
      </section>
      <CityDeliveryNotes cityId={cityId} />
      {cities.isError ? <ErrorState retry={() => void cities.refetch()} /> : null}
      {query && page === 0 ? (
        <div className="mb-6">
          <BasicItemSuggestions query={query} cityId={cityId} />
        </div>
      ) : null}
      <section aria-live="polite" aria-busy={waiting || refreshing}>
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <h2 className="font-semibold">
            {query ? `Resultados para “${query}”` : "Mais encontrados nos mercados"}
          </h2>
          {refreshing ? (
            <span className="text-xs text-muted">Atualizando…</span>
          ) : !waiting && items.data ? (
            <span className="text-xs text-muted">
              {items.data.totalElements.toLocaleString("pt-BR")} produtos
            </span>
          ) : null}
        </div>
        {waiting ? (
          <SkeletonRows rows={5} />
        ) : items.isError ? (
          <ErrorState retry={() => void items.refetch()} />
        ) : !items.data?.content.length ? (
          <EmptyState
            title="Nenhum produto encontrado"
            description={prices.filled ? "Aumente a faixa de preço ou tente outra palavra." : "Tente só a marca, ou a marca e o tamanho (ex.: “ninho 380g”). Mostramos apenas produtos vendidos em mais de um mercado."}
            action={prices.filled ? <NativeButton variant="secondary" onClick={prices.clear}>Limpar faixa de preço</NativeButton> : undefined}
          />
        ) : (
          <>
            <div
              className={`grid gap-3 transition-opacity duration-150 sm:grid-cols-2 sm:gap-4 xl:grid-cols-3 motion-reduce:transition-none ${refreshing ? "opacity-60" : ""}`}
            >
              {items.data.content.map((item) => (
                <CatalogItemCard
                  key={item.id}
                  item={item}
                  href={`/app/comparar/${item.id}?${queryString({ cityId, storeIds: storeIds.join(",") })}`}
                  cityChosen={Boolean(cityId)}
                />
              ))}
            </div>
            <Pagination page={page} totalPages={items.data.totalPages} onChange={setPage} />
          </>
        )}
      </section>
    </>
  );
}

function CatalogItemCard({
  item,
  href,
  cityChosen,
}: {
  item: CatalogItem;
  href: string;
  cityChosen: boolean;
}) {
  const lowestPrice = item.lowestPrice;
  const unitPrice = lowestPrice !== null ? unitPriceFromSize(lowestPrice, item.sizeLabel) : null;

  return (
    <article className="surface flex min-w-0 flex-col p-4 sm:p-5">
      <div className="flex items-start gap-3">
        <CatalogItemThumbnail imageUrl={item.imageUrl} />
        <div className="min-w-0">
          <h3 className="font-semibold leading-6">
            <Link
              to={href}
              className="-my-2 block py-2 hover:text-primary hover:underline focus-visible:outline-2 focus-visible:outline-focus"
            >
              {item.name}
            </Link>
          </h3>
          {!cityChosen ? (
            <p className="mt-1 flex items-center gap-1 text-xs text-muted">
              <Store className="size-3.5 shrink-0" aria-hidden />
              Vendido em {item.storeCount} mercados
            </p>
          ) : null}
        </div>
      </div>
      <div className="mb-5 mt-4 flex-1">
        {lowestPrice !== null ? (
          <>
            <p className="text-sm font-semibold text-success">Mais barato</p>
            <p className="text-3xl font-extrabold tabular-nums">
              {formatCurrency(lowestPrice)}
            </p>
            <p className="mt-1 text-sm font-semibold">no {item.lowestPriceStore}</p>
            {unitPrice ? <p className="mt-1 text-sm text-muted">{unitPrice}</p> : null}
            <p className="mt-2 text-sm">{otherStoresLabel(item)}</p>
            <p className="mt-1 text-xs text-muted">Atualizado {formatUpdatedAt(item.pricesCollectedAt)}</p>
          </>
        ) : (
          <p className="text-sm text-muted">
            {cityChosen
              ? "Sem preço atualizado agora. Os mercados são consultados várias vezes por dia."
              : "Selecione a cidade para consultar preços."}
          </p>
        )}
      </div>
      <div className="flex flex-wrap gap-2">
        <NativeButton
          to={href}
          size="sm"
        >
          Comparar
        </NativeButton>
        <AddToList catalogItem={item} />
      </div>
    </article>
  );
}
