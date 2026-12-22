import { DealsBoard } from "@/features/deals/deals-board";
import { PublicDealsLayout } from "@/features/deals/public-deals";
import { BRAND } from "@/lib/brand";
import { usePageMeta } from "@/lib/page-meta";
import { useCities } from "@/lib/reference-data";
import { useDefaultCityId } from "@/lib/use-default-city";

export function DealsPage() {
  const cityId = useDefaultCityId();
  const cities = useCities();
  const cityName = cities.data?.content.find((city) => city.id === cityId)?.name ?? null;

  usePageMeta({
    title: `Ofertas de supermercado da semana | ${BRAND.name}`,
    description:
      "O que está abaixo do preço de sempre em cada mercado da sua cidade agora, com o menor preço dos últimos 90 dias. "
      + "Atualizado até 3 vezes ao dia.",
    canonicalPath: "/ofertas",
  });

  return (
    <PublicDealsLayout inCity="">
      {cityId ? <DealsBoard cityId={cityId} cityName={cityName} inApp={false} /> : null}
    </PublicDealsLayout>
  );
}
