import { useQuery } from "@tanstack/react-query";
import { authApi } from "@/services/gomo-api";

export const GOOGLE_RETURN_FLAG = "via";

export const GOOGLE_RETURN_VALUE = "google";

const GOOGLE_ERRORS: Record<string, string> = {
  google: "Não foi possível entrar com o Google. Tente de novo ou use seu e-mail e senha.",
  "google-cancelado": "O login com o Google foi cancelado.",
};

export function googleStartPath(destination: string) {
  const back = new URLSearchParams({
    [GOOGLE_RETURN_FLAG]: GOOGLE_RETURN_VALUE,
    depois: destination,
  });

  const start = new URLSearchParams({ next: `/entrar?${back.toString()}` });

  return `/auth/google/start?${start.toString()}`;
}

export function googleErrorMessage(code: string | null) {
  if (!code) {return null;}

  return GOOGLE_ERRORS[code] ?? null;
}

export function cameBackFromGoogle(searchParams: URLSearchParams) {
  return searchParams.get(GOOGLE_RETURN_FLAG) === GOOGLE_RETURN_VALUE;
}

export function useGoogleSignInEnabled() {
  const config = useQuery({
    queryKey: ["auth", "google-config"],
    queryFn: authApi.googleConfig,
    staleTime: 5 * 60_000,
    retry: false,
  });

  return config.data?.enabled === true;
}
