export type TravelMode = "CAR" | "BUS" | "WALK";

export interface TravelSettings {
  mode: TravelMode;
  kmPerLiter: number;
  fuelPrice: number;
  busFare: number;
}

// Fator usual entre a linha reta e as ruas: evita mandar a localização da pessoa a um serviço de rotas.
export const ROAD_FACTOR = 1.3;

export const DEFAULT_TRAVEL_SETTINGS: TravelSettings = {
  mode: "CAR",
  kmPerLiter: 10,
  fuelPrice: 6.2,
  busFare: 5,
};

const STORAGE_KEY = "gomo:travel-settings";

export function loadTravelSettings(): TravelSettings {
  try {
    const stored = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? "null") as Partial<TravelSettings> | null;
    if (!stored) return DEFAULT_TRAVEL_SETTINGS;
    return {
      mode: stored.mode === "BUS" || stored.mode === "WALK" ? stored.mode : "CAR",
      kmPerLiter: positiveOr(stored.kmPerLiter, DEFAULT_TRAVEL_SETTINGS.kmPerLiter),
      fuelPrice: positiveOr(stored.fuelPrice, DEFAULT_TRAVEL_SETTINGS.fuelPrice),
      busFare: positiveOr(stored.busFare, DEFAULT_TRAVEL_SETTINGS.busFare),
    };
  } catch {
    return DEFAULT_TRAVEL_SETTINGS;
  }
}

export function saveTravelSettings(settings: TravelSettings) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(settings));
  } catch {
    // Sem localStorage, os ajustes valem só até fechar a página.
  }
}

interface TravelEstimate {
  extraKm: number;
  extraCost: number;
  netSavings: number;
}

export function estimateTravel(
  settings: TravelSettings,
  savings: number,
  splitRoundTripKm: number,
  singleRoundTripKm: number,
  stops: number,
): TravelEstimate {
  const extraKm = Math.max(0, (splitRoundTripKm - singleRoundTripKm) * ROAD_FACTOR);
  const extraCost =
    settings.mode === "CAR"
      ? (extraKm / settings.kmPerLiter) * settings.fuelPrice
      : settings.mode === "BUS"
        ? Math.max(0, stops - 1) * settings.busFare
        : 0;
  const rounded = Math.round(extraCost * 100) / 100;
  return { extraKm, extraCost: rounded, netSavings: Math.round((savings - rounded) * 100) / 100 };
}

function positiveOr(value: unknown, fallback: number) {
  return typeof value === "number" && Number.isFinite(value) && value > 0 ? value : fallback;
}
