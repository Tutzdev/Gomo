import type { CSSProperties } from "react";
import {
  House,
  ListChecks,
  Plus,
  Search,
  Settings,
  Share2,
  Store,
  Tag,
  TrendingDown,
  type LucideIcon,
} from "lucide-react";
import gomoLogo from "../../../../gomo-logo.png";
import { formatCurrency } from "@/lib/brand";
import { cn } from "@/lib/cn";
import type { HeroComparison } from "./use-hero-comparison";

const sidebar: { label: string; icon: LucideIcon; active?: boolean }[] = [
  { label: "Início", icon: House },
  { label: "Buscar preços", icon: Search, active: true },
  { label: "Minhas listas", icon: ListChecks },
  { label: "Ofertas da semana", icon: Tag },
  { label: "Alertas de preço", icon: TrendingDown },
  { label: "Supermercados", icon: Store },
  { label: "Perfil", icon: Settings },
];

export function HeroShowcase({ comparison }: { comparison: HeroComparison }) {
  const { product, offers, lowest, highest } = comparison;

  return (
    <figure className="hero-board">
      <figcaption className="sr-only">
        O painel do Gomo comparando {product.name} em {offers.length} mercados, de {formatCurrency(lowest)} a{" "}
        {formatCurrency(highest)}.
      </figcaption>

      <div className="hero-board__frame" aria-hidden>
        <div className="hero-board__app">
          <aside className="hero-board__sidebar">
            <img src={gomoLogo} alt="" className="hero-board__logo" />
            <ul>
              {sidebar.map(({ label, icon: Icon, active }) => (
                <li key={label} className={active ? "is-active" : undefined}>
                  <Icon />
                  {label}
                </li>
              ))}
            </ul>
          </aside>

          <div key={product.id} className="hero-board__main">
            <div className="hero-board__toolbar">
              <span className="hero-board__search">
                <Search />
                <span className="truncate">{product.name}</span>
              </span>
            </div>

            <section className="hero-board__compare">
              <header className="hero-board__product">
                <p className="hero-board__product-name min-w-0">{product.name}</p>
                <span className="hero-board__actions">
                  <span className="hero-board__button">
                    <Plus />Adicionar à lista
                  </span>
                  <span className="hero-board__button hero-board__button--icon">
                    <Share2 />
                  </span>
                </span>
              </header>

              {highest > lowest ? (
                <p className="hero-board__savings">
                  Comprando no mais barato você economiza até <strong>{formatCurrency(highest - lowest)}</strong> por
                  unidade.
                </p>
              ) : null}

              <ol className="hero-board__ranking">
                {offers.map((offer, index) => (
                  <li
                    key={offer.store}
                    className={cn(index === 0 && "is-cheapest")}
                    style={{ "--row": index } as CSSProperties}
                  >
                    <span className="hero-board__rank">{index + 1}</span>
                    <span className="hero-board__store">
                      <Store />
                      <span className="hero-board__store-name">{offer.store}</span>
                    </span>
                    <span className="hero-board__price">
                      <strong>{formatCurrency(offer.price)}</strong>
                      <span>{index === 0 ? "Mais barato" : `+${formatCurrency(offer.price - lowest)}`}</span>
                    </span>
                  </li>
                ))}
              </ol>
            </section>
          </div>
        </div>
      </div>
    </figure>
  );
}
