import { Lock } from "lucide-react";
import { Link } from "react-router-dom";
import { useAuth } from "@/features/auth/auth-context";
import { cn } from "@/lib/cn";
import { useUpsell } from "./upsell-context";
import { useVisitorOffer } from "./use-visitor-offer";

/**
 * Stand-in rows for the stores the free plan hides. The rows are decorative placeholders, never real names or
 * prices, so nothing locked leaks into the page.
 */
export function LockedStores({ count, className }: { count: number; className?: string }) {
  const { showUpsell } = useUpsell();
  const { user } = useAuth();
  const { signUpPath, openBeta } = useVisitorOffer();
  if (count <= 0) return null;
  const more = count === 1 ? "+1 mercado" : `+${count} mercados`;
  const placeholderRows = Math.min(count, 3);

  return (
    <div className={cn("locked-stores", className)}>
      <div className="locked-stores__rows" aria-hidden>
        {Array.from({ length: placeholderRows }, (_, index) => (
          <div key={index} className="locked-stores__row">
            <span className="locked-stores__dot" />
            <span className="locked-stores__name" style={{ width: `${46 - index * 7}%` }} />
            <span className="locked-stores__price" />
          </div>
        ))}
      </div>
      {user ? (
        <button
          type="button"
          className="locked-stores__cta"
          onClick={() => showUpsell("LOCKED_STORES", { lockedStores: count })}
        >
          <Lock className="size-4" aria-hidden />
          <span>{more} {count === 1 ? "disponível" : "disponíveis"} no Premium</span>
        </button>
      ) : (
        // A visitor has no plan to upgrade yet: the first step is the account.
        <Link to={signUpPath} className="locked-stores__cta">
          <Lock className="size-4" aria-hidden />
          <span>{openBeta ? `Crie sua conta grátis e veja ${more}` : `Crie sua conta para ver ${more}`}</span>
        </Link>
      )}
    </div>
  );
}

/** Inline explanation of a limit, used when the session already showed its one interruptive upsell. */
export function PlanLimitNotice({ children }: { children: string }) {
  return (
    <p role="status" className="mt-3 flex flex-wrap items-center gap-x-2 gap-y-1 rounded-lg border border-primary/20 bg-primary-soft px-3 py-2.5 text-sm">
      <Lock className="size-4 shrink-0 text-primary-dark" aria-hidden />
      <span>{children}</span>
      <Link to="/assinar" className="font-bold text-primary-dark underline">
        Conhecer o Premium
      </Link>
    </p>
  );
}
