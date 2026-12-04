import { describe, expect, it } from "vitest";
import { parseOpenGroups } from "./sidebar-open-groups";

describe("grupos abertos guardados no navegador", () => {
  it("começa sem grupos quando não há nada guardado", () => {
    expect(parseOpenGroups(null)).toEqual([]);
    expect(parseOpenGroups("")).toEqual([]);
  });

  it("ignora um valor que não é JSON", () => {
    expect(parseOpenGroups("compras,economia")).toEqual([]);
  });

  it("ignora um JSON que não é lista", () => {
    expect(parseOpenGroups('{"compras":true}')).toEqual([]);
  });

  it("descarta o que não é texto dentro da lista", () => {
    expect(parseOpenGroups('["compras", 1, null, "economia", {}]')).toEqual(["compras", "economia"]);
  });

  it("lê a lista guardada", () => {
    expect(parseOpenGroups('["economia"]')).toEqual(["economia"]);
  });
});
