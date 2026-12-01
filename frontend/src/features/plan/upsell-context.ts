import { createContext, useContext } from "react";
import type { UpsellContext, UpsellTrigger } from "./upsell-copy";

interface UpsellOptions {
  interruptive?: boolean;
}

export interface UpsellApi {
  showUpsell: (trigger: UpsellTrigger, context?: UpsellContext, options?: UpsellOptions) => boolean;
}

export const UpsellApiContext = createContext<UpsellApi | null>(null);

export function useUpsell(): UpsellApi {
  const api = useContext(UpsellApiContext);
  if (!api) throw new Error("useUpsell precisa estar dentro de UpsellProvider.");
  return api;
}
