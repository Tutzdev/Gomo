import type { ReactNode } from "react";
import { cn } from "@/lib/cn";
import type { SectionHeading } from "./section-heading";
import "./how-it-works.css";

const features: { text: string; art: ReactNode }[] = [
  { text: "Compare o preço de um produto em todos os mercados.", art: <CompareArt /> },
  { text: "Monte sua lista e veja onde ela sai mais barata.", art: <ListArt /> },
  { text: "Diga quanto quer pagar e o Gomo avisa quando chegar lá.", art: <AlertArt /> },
  { text: "Veja as ofertas de todos os mercados num lugar só.", art: <DealsArt /> },
];

export function FeaturesSection({ heading: Heading = "h2" }: { heading?: SectionHeading }) {
  return (
    <section
      id="como-funciona"
      className="landing-section scroll-mt-20"
      aria-labelledby="how-title"
    >
      <div className="landing-wide">
        <header className="landing-heading landing-heading--center">
          <p className="landing-eyebrow">Como funciona</p>
          <Heading id="how-title" className="landing-heading__title">
            Você pesquisa uma vez. <span className="inline-block">O Gomo compara a cidade toda.</span>
          </Heading>
        </header>

        <ArtDefs />

        <ul className="how-grid">
          {features.map(({ text, art }) => (
            <li key={text} className="how-card">
              <div className="how-art" aria-hidden>
                {art}
              </div>

              <p className="how-card__text">{text}</p>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}

function Moving({ className, children }: { className: string; children: ReactNode }) {
  return (
    <g className={cn("how-moving", className)}>
      <g className="how-moving__inner">{children}</g>
    </g>
  );
}

function ArtDefs() {
  return (
    <svg className="how-defs" aria-hidden focusable="false">
      <defs>
        <linearGradient id="how-face-cream" x1="0" y1="0" x2="0.35" y2="1">
          <stop offset="0" className="how-stop how-stop--cream-hi" />
          <stop offset="1" className="how-stop how-stop--cream-lo" />
        </linearGradient>
        <radialGradient id="how-ground-shadow">
          <stop offset="0" className="how-stop how-stop--shadow" />
          <stop offset="1" className="how-stop how-stop--shadow-fade" />
        </radialGradient>
      </defs>
    </svg>
  );
}

function CompareArt() {
  return (
    <svg viewBox="0 0 120 120">
      <ellipse className="how-ground" cx="62" cy="106" rx="34" ry="5" />

      <Moving className="how-lens">
        <g transform="translate(2.5 3.5)">
          <line
            className="how-side-stroke"
            x1="74"
            y1="74"
            x2="94"
            y2="94"
            strokeWidth="15"
            strokeLinecap="round"
          />
          <circle className="how-side-stroke" cx="52" cy="52" r="26" strokeWidth="12" fill="none" />
        </g>

        <line
          className="how-face-stroke"
          x1="74"
          y1="74"
          x2="94"
          y2="94"
          strokeWidth="15"
          strokeLinecap="round"
        />
        <circle className="how-glass" cx="52" cy="52" r="20" />
        <circle className="how-face-stroke" cx="52" cy="52" r="26" strokeWidth="12" fill="none" />
        <path
          className="how-light-stroke"
          d="M34 38 A24 24 0 0 1 46 29"
          strokeWidth="3.5"
          strokeLinecap="round"
          fill="none"
        />

        <path
          className="how-accent-stroke how-detail how-detail--drop"
          d="M52 41 V62 M44 54 L52 62 L60 54"
          strokeWidth="5"
          strokeLinecap="round"
          strokeLinejoin="round"
          fill="none"
        />
      </Moving>
    </svg>
  );
}

function ListArt() {
  return (
    <svg viewBox="0 0 120 120">
      <ellipse className="how-ground" cx="60" cy="108" rx="34" ry="5" />

      <Moving className="how-bag">
        <path
          className="how-side-stroke"
          d="M44 54 V42 A16 16 0 0 1 76 42 V54"
          strokeWidth="7"
          strokeLinecap="round"
          fill="none"
        />
        <path
          className="how-side"
          transform="translate(3 4)"
          d="M28 50 H92 L88 94 Q87 102 79 102 H41 Q33 102 32 94 Z"
        />
        <path className="how-face" d="M28 50 H92 L88 94 Q87 102 79 102 H41 Q33 102 32 94 Z" />
        <path className="how-light-stroke" d="M33 56 H87" strokeWidth="3" strokeLinecap="round" />
        <circle className="how-deep" cx="44" cy="58" r="3" />
        <circle className="how-deep" cx="76" cy="58" r="3" />

        <path
          className="how-accent-stroke how-detail how-detail--draw"
          d="M47 79 L56 88 L74 70"
          pathLength={1}
          strokeWidth="7"
          strokeLinecap="round"
          strokeLinejoin="round"
          fill="none"
        />
      </Moving>
    </svg>
  );
}

function AlertArt() {
  return (
    <svg viewBox="0 0 120 120">
      <ellipse className="how-ground" cx="60" cy="108" rx="32" ry="5" />

      <Moving className="how-bell">
        <g transform="translate(2.5 3.5)">
          <circle className="how-side" cx="60" cy="92" r="8" />
          <path
            className="how-side how-side-stroke"
            d="M60 24 C44 24 35 37 35 53 V68 L27 81 H93 L85 68 V53 C85 37 76 24 60 24 Z"
            strokeWidth="5"
            strokeLinejoin="round"
          />
        </g>

        <circle className="how-face" cx="60" cy="92" r="8" />
        <path
          className="how-face how-face-stroke"
          d="M60 24 C44 24 35 37 35 53 V68 L27 81 H93 L85 68 V53 C85 37 76 24 60 24 Z"
          strokeWidth="5"
          strokeLinejoin="round"
        />
        <rect className="how-side" x="25" y="78" width="70" height="7" rx="3.5" />
        <circle className="how-face" cx="60" cy="20" r="5.5" />
        <path
          className="how-light-stroke"
          d="M44 46 C45 38 50 32 56 30"
          strokeWidth="4"
          strokeLinecap="round"
          fill="none"
        />
      </Moving>

      <circle
        className="how-accent how-badge how-detail how-detail--pop"
        cx="86"
        cy="30"
        r="9"
        strokeWidth="4"
      />
    </svg>
  );
}

function PriceTag({ children }: { children: ReactNode }) {
  return (
    <>
      <path
        className="how-side how-side-stroke"
        transform="translate(2.5 3.5)"
        d="M-20 -17 H26 V17 H-20 L-34 0 Z"
        strokeWidth="6"
        strokeLinejoin="round"
      />
      <path
        className="how-face how-face-stroke"
        d="M-20 -17 H26 V17 H-20 L-34 0 Z"
        strokeWidth="6"
        strokeLinejoin="round"
      />
      <circle className="how-deep" cx="-20" cy="0" r="4" />
      {children}
    </>
  );
}

function DealsArt() {
  return (
    <svg viewBox="0 0 120 120">
      <ellipse className="how-ground" cx="60" cy="106" rx="36" ry="5" />

      <g transform="translate(66 46) rotate(-26)">
        <Moving className="how-tag how-tag--back">
          <PriceTag>
            <rect className="how-side" x="-8" y="-8" width="28" height="6" rx="3" />
            <rect className="how-side" x="-8" y="3" width="17" height="6" rx="3" />
          </PriceTag>
        </Moving>
      </g>

      <g transform="translate(58 76) rotate(-6)">
        <Moving className="how-tag how-tag--front">
          <PriceTag>
            <g className="how-detail how-detail--pop">
              <circle
                className="how-accent-stroke"
                cx="-1"
                cy="-6"
                r="3.5"
                strokeWidth="3.5"
                fill="none"
              />
              <circle
                className="how-accent-stroke"
                cx="13"
                cy="6"
                r="3.5"
                strokeWidth="3.5"
                fill="none"
              />
              <path
                className="how-accent-stroke"
                d="M14 -9 L-2 9"
                strokeWidth="3.5"
                strokeLinecap="round"
              />
            </g>
          </PriceTag>
        </Moving>
      </g>
    </svg>
  );
}
