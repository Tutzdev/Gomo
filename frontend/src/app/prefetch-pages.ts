type NetworkInformation = { saveData?: boolean };

const FREQUENT_PAGES = [
  () => import("@/routes/app/products-page"),
  () => import("@/routes/app/deals-page"),
  () => import("@/routes/app/shopping-lists-page"),
  () => import("@/routes/app/shopping-list-detail-page"),
  () => import("@/routes/app/stores-page"),
  () => import("@/routes/app/comparison-page"),
];

export function prefetchFrequentPages() {
  const connection = (navigator as Navigator & { connection?: NetworkInformation }).connection;

  if (connection?.saveData) {return;}

  const load = () => FREQUENT_PAGES.forEach((page) => void page().catch(() => undefined));

  if (typeof window.requestIdleCallback === "function") {
    window.requestIdleCallback(load, { timeout: 5000 });
    return;
  }

  window.setTimeout(load, 2000);
}
