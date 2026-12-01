import { useEffect, useState } from "react";

import { apiUrl } from "@/lib/api";

// A VTEX redimensiona pelo endereço (/arquivos/ids/{id}-{w}-{h}/). O Mercafacil só publica a original, e a API do Gomo reduz.
const VTEX_IMAGE = /^(https:\/\/[^/]+\.(?:vtexassets\.com|vteximg\.com\.br)\/arquivos\/ids\/)(\d+)(?:-\d+-\d+)?\//;

const RESIZED_BY_THE_API = new Set(["phygital-files.mercafacil.com"]);

export function productImageUrl(url: string, displayPixels: number) {
  const pixels = Math.ceil(displayPixels * 2);
  if (VTEX_IMAGE.test(url)) {
    return url.replace(VTEX_IMAGE, (_, prefix: string, id: string) => `${prefix}${id}-${pixels}-${pixels}/`);
  }
  if (RESIZED_BY_THE_API.has(hostOf(url))) {
    return apiUrl(`/images/products?src=${encodeURIComponent(url)}&w=${pixels}`);
  }
  return url;
}

function hostOf(url: string) {
  try {
    return new URL(url).hostname;
  } catch {
    return "";
  }
}

export function useProductImage(url: string | null | undefined, displayPixels: number) {
  const [failed, setFailed] = useState<{ url: string; original: boolean } | null>(null);
  if (!url) return { src: null, onError: () => {} };
  const resized = productImageUrl(url, displayPixels);
  const stage = failed?.url === url ? failed : null;
  const src = !stage ? resized : !stage.original && resized !== url ? url : null;
  const onError = () => setFailed({ url, original: stage !== null || resized === url });
  return { src, onError };
}

// O loading="lazy" do navegador começa até 2500 px antes e baixaria todas as fotos da busca de uma vez.
export function useNearViewport<T extends Element>(rootMargin = "300px") {
  const [element, setElement] = useState<T | null>(null);
  const [near, setNear] = useState(false);
  useEffect(() => {
    if (near || !element) return;
    if (typeof IntersectionObserver === "undefined") {
      setNear(true);
      return;
    }
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) setNear(true);
      },
      { rootMargin },
    );
    observer.observe(element);
    return () => observer.disconnect();
  }, [element, near, rootMargin]);
  return { ref: setElement, near };
}
