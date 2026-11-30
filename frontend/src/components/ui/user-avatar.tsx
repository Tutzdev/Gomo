import { useState } from "react";
import { cn } from "@/lib/cn";

interface UserAvatarProps {
  pictureUrl?: string | null;
  className?: string;
}

export function UserAvatar({ pictureUrl, className }: UserAvatarProps) {
  const [broken, setBroken] = useState(false);

  const showPicture = Boolean(pictureUrl) && !broken;

  return (
    <span
      className={cn("grid size-9 shrink-0 place-items-center overflow-hidden rounded-full bg-primary-soft text-primary", className)}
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
