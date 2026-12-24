import { useRef } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { PublicNavbar } from "@/components/layout/public-navbar";
import { useAuth } from "@/features/auth/auth-context";
import { ClosingSection } from "@/features/landing/closing-section";
import { FaqSection } from "@/features/landing/faq-section";
import { FeaturesSection } from "@/features/landing/features-section";
import { HeroSection } from "@/features/landing/hero-section";
import { LandingFooter } from "@/features/landing/landing-footer";
import { MarketsSection } from "@/features/landing/markets-section";
import { PricingSection } from "@/features/landing/pricing-section";
import { useScrollReveal } from "@/features/landing/use-scroll-reveal";
import { usePageMeta } from "@/lib/page-meta";
import { DEFAULT_HEAD } from "@/lib/seo-head";
import "@/features/landing/landing.css";
import "@/features/landing/scroll-reveal.css";

export function LandingPage() {
  const { user } = useAuth();
  const { hash } = useLocation();

  if (user && !hash) {return <Navigate to="/app" replace />;}

  return <LandingContent signedIn={user !== null} />;
}

function LandingContent({ signedIn }: { signedIn: boolean }) {
  const signUpPath = signedIn ? "/app/produtos" : "/entrar?modo=cadastro";
  const pageRef = useRef<HTMLDivElement>(null);
  useScrollReveal(pageRef);

  usePageMeta({
    title: DEFAULT_HEAD.title,
    description: DEFAULT_HEAD.description,
    canonicalPath: "/",
  });

  return (
    <div ref={pageRef} className="landing min-h-screen text-foreground">
      <a href="#conteudo-principal" className="skip-link">Pular para o conteúdo</a>
      <PublicNavbar />

      <main id="conteudo-principal">
        <HeroSection />
        <MarketsSection />
        <FeaturesSection />
        <PricingSection signUpPath={signUpPath} />
        <FaqSection />
        <ClosingSection signUpPath={signUpPath} />
      </main>

      <LandingFooter />
    </div>
  );
}
