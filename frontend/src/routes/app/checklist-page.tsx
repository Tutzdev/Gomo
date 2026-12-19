import { zodResolver } from "@hookform/resolvers/zod";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft, PartyPopper, RotateCcw, Trash2 } from "lucide-react";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate, useParams } from "react-router-dom";
import { z } from "zod";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { EmptyState, ErrorState, InlineError, LoadingState } from "@/components/ui/feedback";
import { TextField } from "@/components/ui/form-field";
import { NativeButton } from "@/components/ui/native-button";
import { PageHeading } from "@/components/page/page-elements";
import { AddChecklistItem } from "@/features/checklists/add-checklist-item";
import { ChecklistItemRow } from "@/features/checklists/checklist-item-row";
import { progressLabel, progressPercent, splitByChecked } from "@/features/checklists/checklist-progress";
import { checklistKey, useChecklistActions } from "@/features/checklists/use-checklist-actions";
import { checklistApi } from "@/services/gomo-api";
import type { Checklist, ChecklistItem } from "@/types/api";

export function ChecklistPage() {
  const { id = "" } = useParams();
  const checklist = useQuery({ queryKey: checklistKey(id), queryFn: () => checklistApi.get(id) });

  return (
    <div className="mx-auto max-w-2xl">
      <Link to="/app/compras" className="mb-4 inline-flex items-center gap-2 text-sm font-semibold text-muted hover:text-foreground">
        <ArrowLeft className="size-4" aria-hidden />
        Voltar às compras
      </Link>

      {checklist.isPending ? <LoadingState label="Abrindo a compra…" /> : checklist.isError ? (
        <ErrorState message={checklist.error.message} retry={() => void checklist.refetch()} />
      ) : (
        <ChecklistDetail checklist={checklist.data} />
      )}
    </div>
  );
}

function ChecklistDetail({ checklist }: { checklist: Checklist }) {
  const navigate = useNavigate();
  const actions = useChecklistActions(checklist.id);
  const [renaming, setRenaming] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const { toPick, checked } = splitByChecked(checklist.items);
  const total = checklist.items.length;
  const percent = progressPercent(checked.length, total);
  const actionError = actions.toggle.error ?? actions.changeQuantity.error ?? actions.removeItem.error ?? actions.uncheckAll.error;

  const row = (item: ChecklistItem) => (
    <ChecklistItemRow
      key={item.id}
      item={item}
      onToggle={() => actions.toggle.mutate(item)}
      onQuantityChange={(quantity) => actions.changeQuantity.mutate({ itemId: item.id, quantity })}
      onRemove={() => actions.removeItem.mutate(item.id)}
    />
  );

  return (
    <>
      <PageHeading
        title={checklist.name}
        description={progressLabel(checked.length, total)}
        action={(
          <NativeButton variant="secondary" onClick={() => setRenaming((value) => !value)}>
            {renaming ? "Cancelar" : "Renomear"}
          </NativeButton>
        )}
      />

      {renaming ? (
        <RenameChecklist
          name={checklist.name}
          saving={actions.rename.isPending}
          error={actions.rename.error?.message ?? null}
          onSave={async (name) => {
            await actions.rename.mutateAsync(name);
            setRenaming(false);
          }}
        />
      ) : null}

      {total ? (
        <div
          className="mb-5 h-2.5 overflow-hidden rounded-full bg-surface-strong"
          role="progressbar"
          aria-label="Itens marcados"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={percent}
        >
          <div className="h-full rounded-full bg-success transition-[width] motion-reduce:transition-none" style={{ width: `${percent}%` }} />
        </div>
      ) : null}

      <AddChecklistItem
        existingNames={checklist.items.map((item) => item.name)}
        adding={actions.addItem.isPending}
        error={actions.addItem.error?.message ?? null}
        onAdd={(item) => actions.addItem.mutateAsync(item)}
      />

      <InlineError>{actionError?.message}</InlineError>

      <section className="mt-6" aria-labelledby="to-pick">
        <h2 id="to-pick" className="text-sm font-bold uppercase tracking-wide text-muted">
          Para pegar ({toPick.length})
        </h2>
        {!total ? (
          <div className="mt-2">
            <EmptyState title="Nenhum item ainda" description="Adicione acima o que você precisa comprar. Depois é só ir marcando." />
          </div>
        ) : toPick.length ? (
          <ul className="mt-2 space-y-2">{toPick.map(row)}</ul>
        ) : (
          <p className="mt-2 flex items-center gap-2 rounded-lg bg-success-soft p-4 text-sm font-semibold text-success" role="status">
            <PartyPopper className="size-5 shrink-0" aria-hidden />
            Tudo marcado. Boa compra!
          </p>
        )}
      </section>

      {checked.length ? (
        <section className="mt-6" aria-labelledby="checked-items">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 id="checked-items" className="text-sm font-bold uppercase tracking-wide text-muted">
              Marcados ({checked.length})
            </h2>
            <NativeButton variant="ghost" size="sm" loading={actions.uncheckAll.isPending} onClick={() => actions.uncheckAll.mutate()}>
              <RotateCcw className="size-4" aria-hidden />
              Desmarcar tudo
            </NativeButton>
          </div>
          <ul className="mt-2 space-y-2">{checked.map(row)}</ul>
        </section>
      ) : null}

      <div className="mt-10 border-t border-border pt-5">
        <NativeButton variant="ghost" onClick={() => setDeleting(true)}>
          <Trash2 className="size-4" aria-hidden />
          Excluir esta compra
        </NativeButton>
      </div>

      <ConfirmDialog
        open={deleting}
        onOpenChange={setDeleting}
        title="Excluir compra?"
        description={`A compra “${checklist.name}” e todos os itens dela serão apagados. Não dá para desfazer.`}
        confirmLabel="Excluir compra"
        loading={actions.remove.isPending}
        error={actions.remove.error?.message}
        onConfirm={() => actions.remove.mutate(undefined, { onSuccess: () => navigate("/app/compras", { replace: true }) })}
      />
    </>
  );
}

const renameSchema = z.object({
  name: z.string().trim().min(1, "Dê um nome para a compra.").max(120),
});

function RenameChecklist({
  name,
  saving,
  error,
  onSave,
}: {
  name: string;
  saving: boolean;
  error: string | null;
  onSave: (name: string) => Promise<void>;
}) {
  const { register, handleSubmit, formState: { errors } } = useForm<z.infer<typeof renameSchema>>({
    resolver: zodResolver(renameSchema),
    defaultValues: { name },
  });

  return (
    <form
      onSubmit={handleSubmit(({ name: newName }) => onSave(newName).catch(() => undefined))}
      className="surface mb-5 grid gap-4 p-4 sm:grid-cols-[1fr_auto] sm:items-end sm:p-5"
      noValidate
    >
      <TextField id="checklist-rename" label="Nome da compra" error={errors.name?.message} autoFocus {...register("name")} />
      <NativeButton type="submit" variant="success" loading={saving}>Salvar nome</NativeButton>
      <InlineError>{error}</InlineError>
    </form>
  );
}
