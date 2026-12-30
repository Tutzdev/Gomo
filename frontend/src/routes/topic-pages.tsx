import { useRef, type ReactNode } from "react";
import { PublicNavbar } from "@/components/layout/public-navbar";
import { useAuth } from "@/features/auth/auth-context";
import { ClosingSection } from "@/features/landing/closing-section";
import { FaqSection } from "@/features/landing/faq-section";
import { FeaturesSection } from "@/features/landing/features-section";
import { LandingFooter } from "@/features/landing/landing-footer";
import { PricingSection } from "@/features/landing/pricing-section";
import { useScrollReveal } from "@/features/landing/use-scroll-reveal";
import { usePageMeta } from "@/lib/page-meta";
import { FAQ_HEAD, HOW_IT_WORKS_HEAD, PLANS_HEAD } from "@/lib/public-heads";
import type { PageHead } from "@/lib/seo-head";
import "@/features/landing/landing.css";
import "@/features/landing/scroll-reveal.css";

export function HowItWorksPage() {
  return (
    <TopicPage head={HOW_IT_WORKS_HEAD}>
      <FeaturesSection heading="h1" />
    </TopicPage>
  );
}

export function PlansPage() {
  const signUpPath = useSignUpPath();

  return (
    <TopicPage head={PLANS_HEAD}>
      <PricingSection signUpPath={signUpPath} heading="h1" />
    </TopicPage>
  );
}

export function FaqPage() {
  return (
    <TopicPage head={FAQ_HEAD}>
      <FaqSection heading="h1" />
    </TopicPage>
  );
}

function TopicPage({ head, children }: { head: PageHead; children: ReactNode }) {
  const signUpPath = useSignUpPath();
  const pageRef = useRef<HTMLDivElement>(null);
  useScrollReveal(pageRef);

  usePageMeta({
    title: head.title,
    description: head.description,
    canonicalPath: head.path,
  });

  return (
    <div ref={pageRef} className="landing min-h-screen text-foreground">
      <a href="#conteudo-principal" className="skip-link">Pular para o conteúdo</a>
      <PublicNavbar />

      <main id="conteudo-principal">
        {children}
        <ClosingSection signUpPath={signUpPath} />
      </main>

      <LandingFooter />
    </div>
  );
}

function useSignUpPath() {
  const { user } = useAuth();

  return user ? "/app/produtos" : "/entrar?modo=cadastro";
}
