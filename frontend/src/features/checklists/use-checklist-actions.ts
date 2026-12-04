import { useMutation, useQueryClient } from "@tanstack/react-query";
import { checklistApi } from "@/services/gomo-api";
import type { Checklist, ChecklistItem } from "@/types/api";

export const checklistKey = (id: string) => ["checklist", id] as const;
export const CHECKLISTS_KEY = ["checklists"] as const;

export function useChecklistActions(id: string) {
  const queryClient = useQueryClient();
  const key = checklistKey(id);

  const update = (change: (checklist: Checklist) => Checklist) =>
    queryClient.setQueryData<Checklist>(key, (current) => current && change(current));

  const updateItem = (itemId: string, change: (item: ChecklistItem) => ChecklistItem) =>
    update((checklist) => ({
      ...checklist,
      items: checklist.items.map((item) => (item.id === itemId ? change(item) : item)),
    }));

  const optimistic = async (change: () => void) => {
    await queryClient.cancelQueries({ queryKey: key });
    const previous = queryClient.getQueryData<Checklist>(key);
    change();
    return { previous };
  };

  const rollback = (_error: Error, _variables: unknown, context?: { previous?: Checklist }) => {
    if (context?.previous) queryClient.setQueryData(key, context.previous);
  };

  const refreshSummaries = () => queryClient.invalidateQueries({ queryKey: CHECKLISTS_KEY });

  const addItem = useMutation({
    mutationFn: (item: { name: string; quantity: number }) => checklistApi.addItem(id, item),
    onSuccess: (added) => {
      update((checklist) => ({ ...checklist, items: [...checklist.items, added] }));
      void refreshSummaries();
    },
  });

  const toggle = useMutation({
    mutationFn: (item: ChecklistItem) =>
      item.checkedAt === null ? checklistApi.check(id, item.id) : checklistApi.uncheck(id, item.id),
    onMutate: (item) => optimistic(() => updateItem(item.id, (current) => ({
      ...current,
      checkedAt: current.checkedAt === null ? new Date().toISOString() : null,
    }))),
    onError: rollback,
    onSuccess: (saved) => updateItem(saved.id, () => saved),
    onSettled: refreshSummaries,
  });

  const changeQuantity = useMutation({
    mutationFn: ({ itemId, quantity }: { itemId: string; quantity: number }) =>
      checklistApi.changeQuantity(id, itemId, quantity),
    onMutate: ({ itemId, quantity }) => optimistic(() => updateItem(itemId, (item) => ({ ...item, quantity }))),
    onError: rollback,
  });

  const removeItem = useMutation({
    mutationFn: (itemId: string) => checklistApi.removeItem(id, itemId),
    onMutate: (itemId) => optimistic(() => update((checklist) => ({
      ...checklist,
      items: checklist.items.filter((item) => item.id !== itemId),
    }))),
    onError: rollback,
    onSettled: refreshSummaries,
  });

  const uncheckAll = useMutation({
    mutationFn: () => checklistApi.uncheckAll(id),
    onSuccess: (checklist) => {
      queryClient.setQueryData(key, checklist);
      void refreshSummaries();
    },
  });

  const rename = useMutation({
    mutationFn: (name: string) => checklistApi.rename(id, name),
    onSuccess: (checklist) => {
      queryClient.setQueryData(key, checklist);
      void refreshSummaries();
    },
  });

  const remove = useMutation({
    mutationFn: () => checklistApi.remove(id),
    onSuccess: () => {
      queryClient.removeQueries({ queryKey: key });
      void refreshSummaries();
    },
  });

  return { addItem, toggle, changeQuantity, removeItem, uncheckAll, rename, remove };
}
