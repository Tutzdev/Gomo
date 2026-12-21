export interface PageHead {
  title: string;
  description: string;
  path?: string;
  noIndex?: boolean;
  jsonLd?: object;
}

export const SITE_NAME = "Gomo";

export const SHARE_IMAGE = {
  path: "/og-image.png",
  width: 1200,
  height: 630,
  alt: "Gomo: descubra em qual mercado sua lista sai mais barata",
};

export const DEFAULT_HEAD: PageHead = {
  title: "Gomo — compare preços de supermercado antes de comprar",
  description:
    "Compare os preços dos supermercados da sua cidade e descubra onde a sua lista sai mais barata. "
    + "Preços dos sites dos mercados, atualizados até 3 vezes ao dia.",
};

export function normalizeSiteUrl(siteUrl: string | undefined) {
  return siteUrl?.trim().replace(/\/+$/, "") || null;
}

export function headTags(head: PageHead, siteUrl: string | null) {
  const canonical = siteUrl && head.path ? `${siteUrl}${head.path}` : null;
  const image = siteUrl ? `${siteUrl}${SHARE_IMAGE.path}` : null;

  const tags = [
    `<title>${escapeHtml(head.title)}</title>`,
    meta("name", "description", head.description),
    head.noIndex ? meta("name", "robots", "noindex") : null,
    canonical ? `<link rel="canonical" href="${escapeHtml(canonical)}">` : null,
    meta("property", "og:type", "website"),
    meta("property", "og:site_name", SITE_NAME),
    meta("property", "og:locale", "pt_BR"),
    meta("property", "og:title", head.title),
    meta("property", "og:description", head.description),
    canonical ? meta("property", "og:url", canonical) : null,
    image ? meta("property", "og:image", image) : null,
    image ? meta("property", "og:image:width", String(SHARE_IMAGE.width)) : null,
    image ? meta("property", "og:image:height", String(SHARE_IMAGE.height)) : null,
    image ? meta("property", "og:image:alt", SHARE_IMAGE.alt) : null,
    meta("name", "twitter:card", "summary_large_image"),
    meta("name", "twitter:title", head.title),
    meta("name", "twitter:description", head.description),
    image ? meta("name", "twitter:image", image) : null,
    head.jsonLd ? `<script type="application/ld+json" data-page-meta="">${scriptJson(head.jsonLd)}</script>` : null,
  ];

  return tags.filter(Boolean).join("\n    ");
}

export function scriptJson(value: unknown) {
  return JSON.stringify(value)
    .replace(/</g, "\\u003c")
    .replace(/>/g, "\\u003e")
    .replace(/&/g, "\\u0026");
}

function meta(attribute: "name" | "property", key: string, content: string) {
  return `<meta ${attribute}="${key}" content="${escapeHtml(content)}">`;
}

function escapeHtml(value: string) {
  return value
    .replace(/&/g, "&amp;")
    .replace(/"/g, "&quot;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}
