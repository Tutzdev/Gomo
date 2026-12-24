import { useParams } from "react-router-dom";
import { ErrorState, LoadingState } from "@/components/ui/feedback";
import { DealsBoard } from "@/features/deals/deals-board";
import { CityLinks, PublicDealsFrame, PublicDealsLayout } from "@/features/deals/public-deals";
import { BRAND } from "@/lib/brand";
import { cityDealsPath, cityFromSlug, pricedStoreNames } from "@/lib/city-deals";
import { inCityPhrase } from "@/lib/city-phrase";
import { usePageMeta } from "@/lib/page-meta";
import { useAllStores, useCities } from "@/lib/reference-data";
import type { City } from "@/types/api";

export function CityDealsPage() {
  const { city: slug = "" } = useParams();
  const cities = useCities();

  if (cities.isError) {
    return (
      <PublicDealsFrame>
        <ErrorState message={cities.error.message} retry={() => void cities.refetch()} />
      </PublicDealsFrame>
    );
  }

  if (!cities.data) {
    return (
      <PublicDealsFrame>
        <LoadingState label="Buscando as ofertas…" />
      </PublicDealsFrame>
    );
  }

  const city = cityFromSlug(cities.data.content, slug);

  return city ? <CityDeals key={city.id} city={city} /> : <UnknownCity />;
}

function CityDeals({ city }: { city: City }) {
  const stores = useAllStores();
  const inCity = inCityPhrase(city.name);

  usePageMeta({
    title: `Ofertas de supermercado${inCity} hoje | ${BRAND.name}`,
    description:
      `O que está abaixo do preço de sempre${inCity} em cada mercado agora, com o menor preço dos últimos 90 dias. `
      + "Atualizado até 3 vezes ao dia.",
    canonicalPath: cityDealsPath(city.name),
  });

  return (
    <PublicDealsLayout inCity={inCity} comparedStores={pricedStoreNames(stores.data?.content ?? [], city.id)}>
      <DealsBoard cityId={city.id} cityName={city.name} inApp={false} />
    </PublicDealsLayout>
  );
}

function UnknownCity() {
  usePageMeta({
    title: `Cidade não encontrada | ${BRAND.name}`,
    noIndex: true,
  });

  return (
    <PublicDealsFrame>
      <h1 className="text-3xl font-extrabold">Cidade não encontrada</h1>
      <p className="mt-2 text-muted">O Gomo ainda não compara preços nesta cidade.</p>
      <CityLinks />
    </PublicDealsFrame>
  );
}
