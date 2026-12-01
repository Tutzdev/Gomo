// O sitemap do backend monta o mesmo endereço (seo/ProductPagePath.java): mude os dois juntos.
const MAXIMUM_SLUG_LENGTH = 80;
const TRAILING_ID = /([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})$/i;

export function productPagePath(id: string, name: string) {
  return `/precos/${productSlug(name)}-${id}`;
}

export function productIdFromSlug(slug: string) {
  return TRAILING_ID.exec(slug)?.[1]?.toLowerCase() ?? null;
}

function productSlug(name: string) {
  let plain = name
    .normalize("NFD")
    .replace(/\p{M}/gu, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "");
  if (plain.length > MAXIMUM_SLUG_LENGTH) plain = plain.slice(0, MAXIMUM_SLUG_LENGTH).replace(/-+$/, "");
  return plain || "produto";
}
