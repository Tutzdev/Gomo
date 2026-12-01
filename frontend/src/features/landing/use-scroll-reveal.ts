import { useLayoutEffect, type RefObject } from "react";

export type Reveals = [selector: string, motion: RevealMotion][];

const PAGE_REVEALS: Reveals = [
  [".hero__title", "focus"],
  [".hero__lead", "rise"],
  [".hero__actions", "rise"],
  ["#como-funciona .landing-heading", "rise"],
  [".how-grid > li", "card"],
  [".how-cta", "rise"],
  [".plans", "card"],
  [".landing-faq .landing-heading", "rise"],
  [".faq-item", "rise"],
  [".landing-closing", "card"],
];

type RevealMotion = "focus" | "rise" | "card" | "fade";

const MAX_STAGGER_STEPS = 5;

export function useScrollReveal(rootRef: RefObject<HTMLElement | null>, reveals: Reveals = PAGE_REVEALS) {
  useLayoutEffect(() => {
    const root = rootRef.current;
    if (!root || !("IntersectionObserver" in window)) return;
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    const motions = new Map<HTMLElement, RevealMotion>();
    for (const [selector, motion] of reveals) {
      for (const element of root.querySelectorAll<HTMLElement>(selector)) motions.set(element, motion);
    }
    const targets = [...motions.keys()];
    const observer = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (!entry.isIntersecting) continue;
          entry.target.classList.add("is-revealed");
          observer.unobserve(entry.target);
        }
      },
      { rootMargin: "0px 0px -8% 0px", threshold: 0.12 },
    );

    for (const target of targets) {
      const siblings = Array.from(target.parentElement?.children ?? []).filter((child) => targets.includes(child as HTMLElement));
      const step = Math.min(siblings.indexOf(target), MAX_STAGGER_STEPS);
      target.style.setProperty("--reveal-step", String(Math.max(step, 0)));
      target.dataset.reveal = motions.get(target);
      target.classList.add("reveal");
      observer.observe(target);
    }

    return () => {
      observer.disconnect();
      for (const target of targets) {
        target.classList.remove("reveal", "is-revealed");
        delete target.dataset.reveal;
      }
    };
  }, [rootRef, reveals]);
}
