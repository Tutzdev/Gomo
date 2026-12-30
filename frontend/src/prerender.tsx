import type { ComponentType } from "react";
import { renderToString } from "react-dom/server";
import { StaticRouter } from "react-router-dom";
import { AppProviders } from "@/app/providers";
import { FAQ_HEAD, HOW_IT_WORKS_HEAD, PLANS_HEAD, PRIVACY_HEAD, TERMS_HEAD, landingHead } from "@/lib/public-heads";
import { DEFAULT_HEAD, headTags, normalizeSiteUrl, type PageHead } from "@/lib/seo-head";
import { LandingPage } from "@/routes/landing-page";
import { PrivacyPage, TermsPage } from "@/routes/legal-pages";
import { FaqPage, HowItWorksPage, PlansPage } from "@/routes/topic-pages";

interface StaticPage {
  file: string;
  path: string;
  head: PageHead;
  Component: ComponentType;
  opensPanelWhenSignedIn?: boolean;
}

const SITE_URL = normalizeSiteUrl(import.meta.env.VITE_SITE_URL);

const PAGES: StaticPage[] = [
  { file: "inicio.html", path: "/", head: landingHead(SITE_URL), Component: LandingPage, opensPanelWhenSignedIn: true },
  { file: "como-funciona.html", path: "/como-funciona", head: HOW_IT_WORKS_HEAD, Component: HowItWorksPage },
  { file: "planos.html", path: "/planos", head: PLANS_HEAD, Component: PlansPage },
  { file: "duvidas.html", path: "/duvidas", head: FAQ_HEAD, Component: FaqPage },
  { file: "termos.html", path: "/termos", head: TERMS_HEAD, Component: TermsPage },
  { file: "privacidade.html", path: "/privacidade", head: PRIVACY_HEAD, Component: PrivacyPage },
];

export const defaultHeadTags = headTags(DEFAULT_HEAD, SITE_URL);

export function renderPages() {
  return PAGES.map(({ file, path, head, Component, opensPanelWhenSignedIn = false }) => ({
    file,
    opensPanelWhenSignedIn,
    headTags: headTags(head, SITE_URL),
    body: renderToString(
      <AppProviders>
        <StaticRouter location={path}>
          <Component />
        </StaticRouter>
      </AppProviders>,
    ),
  }));
}
