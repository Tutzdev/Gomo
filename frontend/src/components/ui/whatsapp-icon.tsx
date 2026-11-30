import { cn } from "@/lib/cn";

export function WhatsAppIcon({ className }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth={2}
      strokeLinecap="round"
      strokeLinejoin="round"
      className={cn("size-5", className)}
      aria-hidden
      focusable="false"
    >
      <path d="M7.75 18.86A8.5 8.5 0 1 0 4.64 15.75L3.5 20.5Z" />
      <path d="M9 9c0 3.3 2.7 6 6 6" />
      <path
        d="M8.2 8.6h1.6M15.4 14.2v1.6"
        strokeWidth={2.6}
      />
      <path d="M13 7.6a3.6 3.6 0 0 1 3.4 3.4" />
    </svg>
  );
}
