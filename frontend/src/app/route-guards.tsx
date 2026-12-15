import { useEffect } from "react";
import { Navigate, Outlet, useLocation } from "react-router-dom";
import { AppShell } from "@/components/layout/app-shell";
import { ErrorState, LoadingState } from "@/components/ui/feedback";
import { useAuth } from "@/features/auth/auth-context";
import { prefetchFrequentPages } from "@/app/prefetch-pages";

export function AppLayout() {
  const { user, loading, sessionError } = useAuth();

  useEffect(prefetchFrequentPages, []);

  if (loading && !user && !sessionError) {
    return (
      <main className="grid min-h-screen place-items-center p-4">
        <LoadingState label="Carregando sua conta…" />
      </main>
    );
  }

  return <AppShell />;
}

export function AccountGuard() {
  const { user, sessionError, refreshUser } = useAuth();
  const { pathname, search, hash } = useLocation();

  if (!user && sessionError) {
    return (
      <ErrorState
        message="Não conseguimos abrir sua conta agora. Tente de novo em alguns minutos. Enquanto isso, você pode buscar preços normalmente."
        retry={() => void refreshUser()}
      />
    );
  }

  if (!user) {return <Navigate to={`/entrar?depois=${encodeURIComponent(pathname + search + hash)}`} replace />;}

  return <Outlet />;
}

export function AdminGuard() {
  const { user } = useAuth();
  return user?.role === "ADMIN" ? <Outlet /> : <Navigate to="/acesso-negado" replace />;
}
