import type { DataRouter } from "react-router-dom";

export function routerReady(router: DataRouter) {
  if (router.state.initialized) {return Promise.resolve();}

  return new Promise<void>((resolve) => {
    const unsubscribe = router.subscribe((state) => {
      if (!state.initialized) {return;}

      unsubscribe();
      resolve();
    });
  });
}
