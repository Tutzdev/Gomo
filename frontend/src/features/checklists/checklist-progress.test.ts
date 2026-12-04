import { describe, expect, it } from "vitest";
import type { ChecklistItem } from "@/types/api";
import { progressLabel, progressPercent, splitByChecked } from "./checklist-progress";

const item = (name: string, checkedAt: string | null): ChecklistItem => ({ id: name, name, quantity: 1, checkedAt });

describe("progresso da compra", () => {
  it("separa o que falta pegar do que já foi marcado, mantendo a ordem", () => {
    const { toPick, checked } = splitByChecked([
      item("Arroz", null),
      item("Feijão", "2026-12-10T12:00:00Z"),
      item("Café", null),
    ]);

    expect(toPick.map(({ name }) => name)).toEqual(["Arroz", "Café"]);
    expect(checked.map(({ name }) => name)).toEqual(["Feijão"]);
  });

  it("conta os itens marcados", () => {
    expect(progressLabel(0, 0)).toBe("Nenhum item ainda");
    expect(progressLabel(1, 3)).toBe("1 de 3 itens marcados");
    expect(progressLabel(0, 1)).toBe("0 de 1 item marcado");
    expect(progressLabel(4, 4)).toBe("Todos os 4 itens marcados");
  });

  it("calcula a barra de progresso sem dividir por zero", () => {
    expect(progressPercent(0, 0)).toBe(0);
    expect(progressPercent(1, 3)).toBe(33);
    expect(progressPercent(2, 2)).toBe(100);
  });
});
