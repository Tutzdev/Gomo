import { describe, expect, it } from "vitest";
import { initials } from "./initials";

describe("iniciais do nome", () => {
  it("usa a primeira letra de um nome só", () => {
    expect(initials("Arthur")).toBe("A");
  });

  it("usa o primeiro e o último nome, em maiúsculas", () => {
    expect(initials("arthur silva santos")).toBe("AS");
  });

  it("ignora espaços sobrando", () => {
    expect(initials("  Ana   Souza  ")).toBe("AS");
  });

  it("devolve vazio para nome vazio", () => {
    expect(initials("")).toBe("");
    expect(initials("   ")).toBe("");
  });

  it("mantém os acentos", () => {
    expect(initials("élio ávila")).toBe("ÉÁ");
  });
});
