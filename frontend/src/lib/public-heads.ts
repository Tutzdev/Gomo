import { DEFAULT_HEAD, SITE_NAME, type PageHead } from "./seo-head";

const SLOGAN = "compare antes de comprar";
const SEARCH_NAME = "Gomo Preços";

export function landingHead(siteUrl: string | null): PageHead {
  return {
    ...DEFAULT_HEAD,
    path: "/",
    jsonLd: siteUrl ? landingGraph(siteUrl) : undefined,
  };
}

export const HOW_IT_WORKS_HEAD: PageHead = {
  title: `Como funciona a comparação de preços | ${SITE_NAME}`,
  description: "Pesquise um produto ou monte a lista, e o Gomo mostra em qual supermercado da sua cidade sai mais barato.",
  path: "/como-funciona",
};

export const PLANS_HEAD: PageHead = {
  title: `Planos e preços: grátis e Premium | ${SITE_NAME}`,
  description: "Compare preços de supermercado de graça, sem cartão. Veja o que o Premium acrescenta e quanto custa por mês ou por ano.",
  path: "/planos",
};

export const FAQ_HEAD: PageHead = {
  title: `Dúvidas frequentes | ${SITE_NAME}`,
  description: "De onde vêm os preços, com que frequência são atualizados, quais mercados aparecem e quanto custa usar o Gomo.",
  path: "/duvidas",
};

export const TERMS_HEAD: PageHead = {
  title: `Termos de Uso | ${SITE_NAME}`,
  description: "As regras para usar o Gomo: o que o serviço oferece, os planos grátis e Premium, pagamento e cancelamento.",
  path: "/termos",
};

export const PRIVACY_HEAD: PageHead = {
  title: `Política de Privacidade | ${SITE_NAME}`,
  description: "Quais dados o Gomo guarda sobre você, para quê e como você controla esses dados, conforme a LGPD.",
  path: "/privacidade",
};

function landingGraph(siteUrl: string) {
  const home = `${siteUrl}/`;
  const organization = `${siteUrl}/#organization`;

  return {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "Organization",
        "@id": organization,
        name: SITE_NAME,
        alternateName: SEARCH_NAME,
        url: home,
        slogan: SLOGAN,
        logo: {
          "@type": "ImageObject",
          url: `${siteUrl}/icon-512.png`,
          width: 512,
          height: 512,
        },
      },
      {
        "@type": "WebSite",
        "@id": `${siteUrl}/#website`,
        name: SITE_NAME,
        alternateName: [SEARCH_NAME, new URL(siteUrl).hostname],
        url: home,
        description: DEFAULT_HEAD.description,
        inLanguage: "pt-BR",
        publisher: { "@id": organization },
      },
      {
        "@type": "WebApplication",
        "@id": `${siteUrl}/#webapp`,
        name: SITE_NAME,
        url: home,
        applicationCategory: "ShoppingApplication",
        operatingSystem: "Web",
        inLanguage: "pt-BR",
        description: "Compara os preços que os supermercados publicam nos próprios sites e mostra onde a lista sai mais barata.",
        publisher: { "@id": organization },
      },
    ],
  };
}
