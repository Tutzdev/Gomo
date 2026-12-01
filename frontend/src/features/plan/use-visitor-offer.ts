import { useQuery } from "@tanstack/react-query";
import { useLocation } from "react-router-dom";
import { planApi } from "@/services/gomo-api";

export function useVisitorOffer() {
  const { pathname, search } = useLocation();
  const offer = useQuery({ queryKey: ["plan-offer"], queryFn: planApi.offer, staleTime: 30 * 60 * 1000 });
  return {
    signUpPath: `/entrar?modo=cadastro&depois=${encodeURIComponent(pathname + search)}`,
    openBeta: Boolean(offer.data?.openBeta),
  };
}
