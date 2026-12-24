export const SIGNED_IN_KEY = "gomo:signed-in";

export function hasSignedInHint() {
  try {
    return window.localStorage.getItem(SIGNED_IN_KEY) !== null;
  } catch {
    return false;
  }
}

export function rememberSignedIn(signedIn: boolean) {
  try {
    if (signedIn) {
      window.localStorage.setItem(SIGNED_IN_KEY, "1");
      return;
    }

    window.localStorage.removeItem(SIGNED_IN_KEY);
  } catch {
    // Sem localStorage (modo privado), a página inicial só vai para o painel depois de conferir a sessão.
  }
}
