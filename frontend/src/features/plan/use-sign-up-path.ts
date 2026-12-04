import { useLocation } from "react-router-dom";

export function useSignUpPath() {
  const { pathname, search } = useLocation();
  return `/entrar?modo=cadastro&depois=${encodeURIComponent(pathname + search)}`;
}
