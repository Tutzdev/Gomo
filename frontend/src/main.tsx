import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { RouterProvider } from "react-router-dom";
import { AppProviders } from "@/app/providers";
import { router } from "@/app/router";
import { routerReady } from "@/app/router-ready";
import { startObservability } from "@/lib/observability";
import "@/index.css";

startObservability();

const container = document.getElementById("root")!;

if (container.hasChildNodes()) {
  void routerReady(router).then(mount);
} else {
  mount();
}

function mount() {
  createRoot(container).render(
    <StrictMode>
      <AppProviders>
        <RouterProvider router={router} />
      </AppProviders>
    </StrictMode>,
  );
}
