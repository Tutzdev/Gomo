import type { ChecklistItem } from "@/types/api";

export function splitByChecked(items: ChecklistItem[]) {
  return {
    toPick: items.filter((item) => item.checkedAt === null),
    checked: items.filter((item) => item.checkedAt !== null),
  };
}

export function progressLabel(checked: number, total: number) {
  if (total === 0) return "Nenhum item ainda";
  if (checked === total) return total === 1 ? "O único item já está marcado" : `Todos os ${total} itens marcados`;
  return `${checked} de ${total} ${total === 1 ? "item marcado" : "itens marcados"}`;
}

export function progressPercent(checked: number, total: number) {
  return total === 0 ? 0 : Math.round((checked / total) * 100);
}
