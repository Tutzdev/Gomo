import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { PublicNavbar } from "@/components/layout/public-navbar";
import { LandingFooter } from "@/features/landing/landing-footer";
import { UpsellProvider } from "@/features/plan/upsell-provider";
import { BRAND } from "@/lib/brand";
import { citiesWithPrices, cityDealsPath } from "@/lib/city-deals";
import { useAllStores, useCities } from "@/lib/reference-data";
import "@/features/landing/landing.css";

interface PublicDealsLayoutProps {
  inCity: string;
  comparedStores?: string[];
  storesNote?: string | null;
  children: ReactNode;
}

export function PublicDealsLayout({ inCity, comparedStores = [], storesNote, children }: PublicDealsLayoutProps) {
  return (
    <PublicDealsFrame>
      <nav aria-label="Você está em" className="mb-5 text-sm text-muted">
        <Link to="/" className="font-semibold hover:text-foreground hover:underline">{BRAND.name}</Link>
        <span aria-hidden> › </span>
        <span>Ofertas{inCity}</span>
      </nav>
      <h1 className="text-3xl font-extrabold leading-tight tracking-tight sm:text-4xl">Ofertas da semana{inCity}</h1>
      <p className="mt-2 max-w-2xl text-muted">
        Não é o folheto do mercado: é o que está mais barato que o normal agora, comparando com o preço de cada
        dia do último mês.
      </p>
      {comparedStores.length ? (
        <p className="mt-2 max-w-2xl text-sm text-muted">
          Mercados comparados: {comparedStores.join(", ")}.{storesNote ? ` ${storesNote}` : ""}
        </p>
      ) : null}
      <CityLinks />
      <div className="mt-6">{children}</div>
    </PublicDealsFrame>
  );
}

export function PublicDealsFrame({ children }: { children: ReactNode }) {
  return (
    <UpsellProvider>
      <div className="landing min-h-screen bg-[#f7f7f8] text-foreground">
        <a href="#conteudo-principal" className="skip-link">Pular para o conteúdo</a>
        <PublicNavbar />
        <main id="conteudo-principal" className="mx-auto w-full max-w-6xl px-4 py-8 sm:px-6 sm:py-12">
          {children}
        </main>
        <LandingFooter />
      </div>
    </UpsellProvider>
  );
}

export function CityLinks() {
  const cities = useCities();
  const stores = useAllStores();
  const listed = citiesWithPrices(cities.data?.content ?? [], stores.data?.content ?? []);

  if (!listed.length) {return null;}

  return (
    <nav aria-label="Ofertas por cidade" className="mt-4">
      <ul className="flex flex-wrap gap-x-4 gap-y-2 text-sm font-semibold">
        {listed.map((city) => (
          <li key={city.id}>
            <Link to={cityDealsPath(city.name)} className="text-primary hover:underline">{city.name}</Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}
