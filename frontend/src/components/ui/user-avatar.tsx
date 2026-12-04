import { useState } from "react";
import { cn } from "@/lib/cn";
import { initials } from "@/lib/initials";

type AvatarTone = "soft" | "sidebar";

const TONES: Record<AvatarTone, string> = {
  soft: "bg-primary-soft text-primary",
  sidebar: "bg-white text-sidebar",
};

interface UserAvatarProps {
  pictureUrl?: string | null;
  name?: string;
  tone?: AvatarTone;
  className?: string;
}

export function UserAvatar({ pictureUrl, name, tone = "soft", className = "size-9" }: UserAvatarProps) {
  const [broken, setBroken] = useState(false);

  const showPicture = Boolean(pictureUrl) && !broken;
  const letters = name ? initials(name) : "";

  return (
    <span
      className={cn("grid shrink-0 place-items-center overflow-hidden rounded-full", TONES[tone], className)}
      aria-hidden
    >
      {showPicture ? (
        <img
          src={pictureUrl ?? undefined}
          alt=""
          referrerPolicy="no-referrer"
          className="size-full object-cover"
          onError={() => setBroken(true)}
        />
      ) : letters ? (
        <span className="text-xs font-bold leading-none">{letters}</span>
      ) : (
        <DefaultAvatar />
      )}
    </span>
  );
}

function DefaultAvatar() {
  return (
    <svg
      viewBox="0 0 40 40"
      fill="currentColor"
      className="size-full"
      focusable="false"
    >
      <circle
        cx="20"
        cy="15.5"
        r="6.5"
      />
      <path d="M6 40c0-8 6.3-13.5 14-13.5S34 32 34 40Z" />
    </svg>
  );
}
