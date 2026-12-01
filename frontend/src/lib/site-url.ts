export function siteUrl(path = "/") {
  const base = (import.meta.env.VITE_SITE_URL || window.location.origin).replace(/\/+$/, "");
  return `${base}${path}`;
}
