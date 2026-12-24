import { readFileSync } from "node:fs";
import path from "node:path";
import { afterEach, describe, expect, it, vi } from "vitest";
import { SIGNED_IN_KEY, hasSignedInHint, rememberSignedIn } from "./signed-in-hint";

const entryScript = readFileSync(path.resolve("public/entrada.js"), "utf8");

function fakeStorage() {
  const values = new Map<string, string>();

  return {
    getItem: (key: string) => values.get(key) ?? null,
    setItem: (key: string, value: string) => void values.set(key, value),
    removeItem: (key: string) => void values.delete(key),
  };
}

function openSite(storage: Pick<Storage, "getItem">, pathname = "/", hash = "") {
  const replace = vi.fn();
  const root = { hidden: false };

  new Function("location", "localStorage", "document", entryScript)(
    { pathname, hash, replace },
    storage,
    { documentElement: root },
  );

  return { replace, root };
}

describe("entrada no site", () => {
  afterEach(() => vi.unstubAllGlobals());

  it("leva quem já entrou direto ao painel, sem mostrar a página inicial", () => {
    const localStorage = fakeStorage();
    vi.stubGlobal("window", { localStorage });
    rememberSignedIn(true);

    const { replace, root } = openSite(localStorage);

    expect(hasSignedInHint()).toBe(true);
    expect(replace).toHaveBeenCalledWith("/app");
    expect(root.hidden).toBe(true);
  });

  it("mostra a página inicial a quem nunca entrou ou saiu da conta", () => {
    const localStorage = fakeStorage();
    vi.stubGlobal("window", { localStorage });

    expect(openSite(localStorage).replace).not.toHaveBeenCalled();

    rememberSignedIn(true);
    rememberSignedIn(false);

    expect(hasSignedInHint()).toBe(false);
    expect(openSite(localStorage).replace).not.toHaveBeenCalled();
  });

  it("respeita os links para uma parte da página inicial", () => {
    const localStorage = fakeStorage();
    localStorage.setItem(SIGNED_IN_KEY, "1");

    expect(openSite(localStorage, "/", "#preco").replace).not.toHaveBeenCalled();
  });

  it("abre normalmente quando o navegador bloqueia o armazenamento", () => {
    const blocked = {
      getItem: () => {
        throw new Error("blocked");
      },
    };

    const { replace, root } = openSite(blocked);

    expect(replace).not.toHaveBeenCalled();
    expect(root.hidden).toBe(false);
  });
});
