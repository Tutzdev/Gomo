import { describe, expect, it } from "vitest";
import {
  activeGroupId,
  isGroupActive,
  isNavigationGroup,
  navigation,
  sidebarNavigation,
  userMenuNavigation,
  visibleSidebar,
  visibleUserMenu,
  type SidebarEntry,
} from "./navigation";

const labelsOf = (entries: SidebarEntry[]) =>
  entries.map((entry) =>
    isNavigationGroup(entry) ? { [entry.label]: entry.children.map(({ label }) => label) } : entry.label,
  );

const groupById = (id: string) => {
  const group = sidebarNavigation.filter(isNavigationGroup).find((entry) => entry.id === id);

  if (!group) {throw new Error(`Grupo ${id} não existe`);}

  return group;
};

describe("barra lateral em grupos", () => {
  it("mostra ao visitante só o que é aberto, sem o Início", () => {
    expect(labelsOf(visibleSidebar(null))).toEqual([
      { Compras: ["Buscar preços", "Supermercados"] },
      { Economia: ["Ofertas da semana"] },
    ]);
  });

  it("mostra à conta comum o Início e os grupos completos", () => {
    expect(labelsOf(visibleSidebar("USER"))).toEqual([
      "Início",
      { Compras: ["Buscar preços", "Minhas listas", "Minhas compras", "Supermercados"] },
      { Economia: ["Ofertas da semana", "Alertas de preço", "Minha economia"] },
    ]);
  });

  it("mostra ao admin a mesma barra da conta comum", () => {
    expect(labelsOf(visibleSidebar("ADMIN"))).toEqual(labelsOf(visibleSidebar("USER")));
  });

  it("não altera a configuração original ao filtrar para o visitante", () => {
    visibleSidebar(null);

    expect(groupById("compras").children).toHaveLength(4);
  });
});

describe("menu do usuário", () => {
  it("fica vazio para o visitante", () => {
    expect(visibleUserMenu(null)).toEqual([]);
  });

  it("mostra só o Perfil para a conta comum", () => {
    expect(visibleUserMenu("USER").map(({ label }) => label)).toEqual(["Perfil"]);
  });

  it("mostra a Administração só para o admin", () => {
    expect(visibleUserMenu("ADMIN").map(({ label }) => label)).toEqual(["Perfil", "Administração"]);
  });
});

describe("grupo da página atual", () => {
  it("acha o grupo pelas páginas internas de um item", () => {
    expect(activeGroupId("/app/listas/123")).toBe("compras");
    expect(activeGroupId("/app/alertas")).toBe("economia");
  });

  it("acha o grupo pelas rotas que também ativam um item", () => {
    expect(activeGroupId("/app/comparar/x")).toBe("compras");
  });

  it("não acha grupo para itens soltos e do menu do usuário", () => {
    expect(activeGroupId("/app")).toBeUndefined();
    expect(activeGroupId("/app/perfil")).toBeUndefined();
  });

  it("marca o grupo como ativo só quando um filho está ativo", () => {
    expect(isGroupActive(groupById("economia"), "/app/ofertas")).toBe(true);
    expect(isGroupActive(groupById("economia"), "/app/produtos")).toBe(false);
  });
});

describe("lista plana da barra do celular", () => {
  it("tem todos os itens da barra lateral e do menu do usuário, sem repetir", () => {
    const sidebarItems = sidebarNavigation.flatMap((entry) => (isNavigationGroup(entry) ? entry.children : [entry]));
    const expected = [...sidebarItems, ...userMenuNavigation].map(({ to }) => to);
    const paths = navigation.map(({ to }) => to);

    expect(paths).toEqual(expected);
    expect(new Set(paths).size).toBe(paths.length);
  });
});
