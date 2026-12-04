import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Plus, ShoppingBasket, Trash2 } from "lucide-react";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router-dom";
import { z } from "zod";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { ErrorState, InlineError, SkeletonRows } from "@/components/ui/feedback";
import { TextField } from "@/components/ui/form-field";
import { NativeButton } from "@/components/ui/native-button";
import { PageHeading } from "@/components/page/page-elements";
import { progressLabel, progressPercent } from "@/features/checklists/checklist-progress";
import { CHECKLISTS_KEY } from "@/features/checklists/use-checklist-actions";
import { ApiError } from "@/lib/api";
import { formatUpdatedAt } from "@/lib/brand";
import { checklistApi } from "@/services/gomo-api";
import type { ChecklistSummary } from "@/types/api";

const schema = z.object({
  name: z.string().trim().min(1, "Dê um nome para a compra.").max(120),
});
type Values = z.infer<typeof schema>;

export function ChecklistsPage() {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [showForm, setShowForm] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<ChecklistSummary | null>(null);
  const [apiError, setApiError] = useState<string | null>(null);
  const checklists = useQuery({ queryKey: CHECKLISTS_KEY, queryFn: checklistApi.list });
  const { register, handleSubmit, reset, formState: { errors, isSubmitting } } = useForm<Values>({
    resolver: zodResolver(schema),
  });
  const removeChecklist = useMutation({
    mutationFn: checklistApi.remove,
    onSuccess: async () => {
      setDeleteTarget(null);
      await queryClient.invalidateQueries({ queryKey: CHECKLISTS_KEY });
    },
  });

  const createChecklist = handleSubmit(async ({ name }) => {
    setApiError(null);

    try {
      const created = await checklistApi.create(name);
      reset();
      setShowForm(false);
      await queryClient.invalidateQueries({ queryKey: CHECKLISTS_KEY });
      navigate(`/app/compras/${created.id}`);
    } catch (error) {
      setApiError(error instanceof ApiError ? error.message : "Não foi possível criar a compra.");
    }
  });

  const empty = checklists.isSuccess && !checklists.data.length;

  return (
    <>
      <PageHeading
        title="Minhas compras"
        description="Dê um nome à compra, anote o que precisa e vá marcando no mercado. Sem preço e sem mercado."
        action={empty ? undefined : (
          <NativeButton onClick={() => setShowForm((value) => !value)}>
            <Plus className="size-4" aria-hidden />
            Nova compra
          </NativeButton>
        )}
      />

      {showForm || empty ? (
        <form onSubmit={createChecklist} className="surface mb-5 grid gap-4 p-4 sm:p-5" noValidate>
          {empty ? (
            <div>
              <h2 className="text-lg font-bold text-foreground">Comece sua primeira compra</h2>
              <p className="mt-1 text-sm text-muted">
                Dê um nome, como “Compra do mês” ou “Churrasco de sábado”, e depois adicione os itens.
              </p>
            </div>
          ) : null}

          <div className="grid gap-4 sm:grid-cols-[1fr_auto] sm:items-end">
            <TextField
              id="checklist-name"
              label="Nome da compra"
              placeholder="Ex.: Compra do mês"
              error={errors.name?.message}
              {...register("name")}
            />
            <NativeButton type="submit" loading={isSubmitting}>Criar compra</NativeButton>
          </div>

          <InlineError>{apiError}</InlineError>
        </form>
      ) : null}

      {checklists.isLoading ? <SkeletonRows rows={4} /> : checklists.isError ? (
        <ErrorState retry={() => void checklists.refetch()} />
      ) : empty ? null : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {checklists.data?.map((checklist) => (
            <ChecklistCard key={checklist.id} checklist={checklist} onDelete={() => setDeleteTarget(checklist)} />
          ))}
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title="Excluir compra?"
        description={`A compra “${deleteTarget?.name ?? ""}” e todos os itens dela serão apagados. Não dá para desfazer.`}
        confirmLabel="Excluir compra"
        loading={removeChecklist.isPending}
        error={removeChecklist.error?.message}
        onConfirm={() => deleteTarget && removeChecklist.mutate(deleteTarget.id)}
      />
    </>
  );
}

function ChecklistCard({ checklist, onDelete }: { checklist: ChecklistSummary; onDelete: () => void }) {
  const percent = progressPercent(checklist.checkedCount, checklist.itemCount);

  return (
    <article className="surface anim-trigger p-5">
      <div className="flex items-start justify-between gap-4">
        <span className="grid size-10 place-items-center rounded-lg bg-primary-soft text-primary">
          <ShoppingBasket className="size-5" aria-hidden />
        </span>
        <button type="button" className="icon-button" aria-label={`Excluir compra ${checklist.name}`} onClick={onDelete}>
          <Trash2 className="size-4" aria-hidden />
        </button>
      </div>

      <h2 className="mt-4 break-words font-bold">{checklist.name}</h2>
      <p className="mt-2 text-sm text-muted">{progressLabel(checklist.checkedCount, checklist.itemCount)}</p>
      <div
        className="mt-2 h-2 overflow-hidden rounded-full bg-surface-strong"
        role="progressbar"
        aria-label={`Itens marcados em ${checklist.name}`}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={percent}
      >
        <div className="h-full rounded-full bg-success transition-[width] motion-reduce:transition-none" style={{ width: `${percent}%` }} />
      </div>

      <p className="mt-4 text-xs text-muted">Atualizada {formatUpdatedAt(checklist.updatedAt)}</p>
      <Link to={`/app/compras/${checklist.id}`} className="mt-5 inline-flex min-h-11 items-center font-bold text-primary hover:underline">
        Abrir compra
      </Link>
    </article>
  );
}
