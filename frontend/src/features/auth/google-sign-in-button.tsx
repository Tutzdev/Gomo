import { useState } from "react";
import { GoogleIcon } from "@/components/ui/google-icon";
import { googleStartPath } from "@/features/auth/google-sign-in";
import { apiUrl } from "@/lib/api";
import { cn } from "@/lib/cn";

interface GoogleSignInButtonProps {
  destination: string;
  label: string;
}

export function GoogleSignInButton({ destination, label }: GoogleSignInButtonProps) {
  const [leaving, setLeaving] = useState(false);

  return (
    <a
      href={apiUrl(googleStartPath(destination))}
      onClick={() => setLeaving(true)}
      aria-busy={leaving}
      className={cn(
        "flex min-h-12 w-full items-center justify-center gap-3 rounded-lg border border-border bg-white px-4",
        "text-[0.95rem] font-semibold text-foreground shadow-[0_1px_2px_rgba(50,20,18,0.06)]",
        "transition-colors hover:border-[#c9c9cf] hover:bg-[#f7f7f8]",
        "focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus",
        leaving && "pointer-events-none opacity-70",
      )}
    >
      <span className="grid size-7 place-items-center rounded-full bg-white">
        <GoogleIcon />
      </span>
      {leaving ? "Abrindo o Google…" : label}
    </a>
  );
}

export function AuthDivider() {
  return (
    <div className="my-6 flex items-center gap-3 text-xs font-semibold uppercase tracking-[0.12em] text-muted">
      <span className="h-px flex-1 bg-border" />
      ou com e-mail
      <span className="h-px flex-1 bg-border" />
    </div>
  );
}
