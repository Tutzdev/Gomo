import { useAuth } from "@/features/auth/auth-context";

export type PlanAction =
  | { kind: "sign-up"; to: string }
  | { kind: "has-premium" }
  | { kind: "free" };

export function usePlanAction(): PlanAction {
  const { user } = useAuth();

  if (!user) return { kind: "sign-up", to: "/entrar?modo=cadastro&depois=/assinar" };
  if (user.premium) return { kind: "has-premium" };
  return { kind: "free" };
}
