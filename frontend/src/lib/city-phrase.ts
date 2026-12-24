const CITIES_WITH_ARTICLE = new Set(["Rio de Janeiro"]);

export function inCityPhrase(cityName?: string | null) {
  return cityName ? ` ${CITIES_WITH_ARTICLE.has(cityName) ? "no" : "em"} ${cityName}` : "";
}

export function ofCityPhrase(cityName?: string | null) {
  return cityName ? ` ${CITIES_WITH_ARTICLE.has(cityName) ? "do" : "de"} ${cityName}` : "";
}
