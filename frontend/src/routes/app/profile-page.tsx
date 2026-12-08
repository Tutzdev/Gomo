import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { BadgeCheck, Download, KeyRound, LogOut, MailCheck, MapPin, Trash2 } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { ErrorState, InlineError, LoadingState } from "@/components/ui/feedback";
import { SelectField, TextField } from "@/components/ui/form-field";
import { GoogleIcon } from "@/components/ui/google-icon";
import { NativeButton } from "@/components/ui/native-button";
import { UserAvatar } from "@/components/ui/user-avatar";
import { PageHeading, StatusBadge } from "@/components/page/page-elements";
import { useAuth } from "@/features/auth/auth-context";
import { ApiError } from "@/lib/api";
import { authApi, catalogApi, preferenceApi, subscriptionApi } from "@/services/gomo-api";
import type { User } from "@/types/api";

export function ProfilePage() {
  const { user, refreshUser } = useAuth();
  const queryClient = useQueryClient();
  const [name, setName] = useState(user?.name ?? "");
  const [preferredCityId, setPreferredCityId] = useState("");
  const [profileMessage, setProfileMessage] = useState<string | null>(null);
  const [emailMessage, setEmailMessage] = useState<string | null>(null);
  const preferences = useQuery({ queryKey: ["preferences"], queryFn: preferenceApi.get });
  const cities = useQuery({ queryKey: ["cities", "profile"], queryFn: () => catalogApi.cities(undefined, 0, 100) });

  useEffect(() => { if (preferences.data) setPreferredCityId(preferences.data.preferredCityId ?? ""); }, [preferences.data]);
  const updateProfile = useMutation({ mutationFn: () => authApi.updateUser(name.trim()), onSuccess: async () => { setProfileMessage("Nome atualizado com sucesso."); await refreshUser(); }, onError: (error) => setProfileMessage(error instanceof ApiError ? error.message : "Não foi possível atualizar o nome.") });
  const updateCity = useMutation({ mutationFn: () => preferredCityId ? preferenceApi.setCity(preferredCityId) : preferenceApi.clearCity(), onSuccess: async (data) => { queryClient.setQueryData(["preferences"], data); setProfileMessage("Cidade preferida atualizada."); }, onError: (error) => setProfileMessage(error instanceof ApiError ? error.message : "Não foi possível atualizar a cidade.") });
  const requestVerification = useMutation({ mutationFn: authApi.requestEmailVerification, onSuccess: () => setEmailMessage("Solicitação enviada. Verifique seu e-mail."), onError: (error) => setEmailMessage(error instanceof ApiError ? error.message : "Não foi possível solicitar a verificação.") });

  if (!user || preferences.isLoading || cities.isLoading) return <LoadingState />;
  if (preferences.isError || cities.isError) return <ErrorState retry={() => void Promise.all([preferences.refetch(), cities.refetch()])} />;

  return (
    <>
      <PageHeading title="Perfil" description="Seus dados, sua cidade e a confirmação do seu e-mail." />
      <div className="grid gap-6 xl:grid-cols-2">
        <section className="surface anim-trigger p-5 sm:p-6">
          <AccountHeader user={user} />
          <form className="mt-6 space-y-4" onSubmit={(event) => { event.preventDefault(); updateProfile.mutate(); }}>
            <TextField id="profile-name" label="Nome" value={name} maxLength={120} onChange={(event) => setName(event.target.value)} required />
            <TextField id="profile-email" label="E-mail" value={user.email} disabled readOnly />
            <div className="flex flex-wrap items-center justify-between gap-3 rounded-lg border border-border p-4"><div><p className="text-sm font-semibold">Verificação do e-mail</p><div className="mt-2"><StatusBadge tone={user.emailVerified ? "success" : "warning"}>{user.emailVerified ? "Verificado" : "Pendente"}</StatusBadge></div></div>{!user.emailVerified ? <NativeButton type="button" variant="secondary" loading={requestVerification.isPending} onClick={() => requestVerification.mutate()}><MailCheck className="size-4" aria-hidden />Reenviar verificação</NativeButton> : <BadgeCheck className="size-6 text-success" aria-hidden />}</div>
            <InlineError>{emailMessage}</InlineError>
            <NativeButton type="submit" loading={updateProfile.isPending} disabled={!name.trim()}>Salvar nome</NativeButton>
          </form>
        </section>

        <section className="surface anim-trigger p-5 sm:p-6">
          <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-lg bg-primary-soft text-primary"><MapPin className="size-5" aria-hidden /></span><div><h2 className="font-bold">Preferências de compra</h2><p className="text-sm text-muted">Usamos a cidade para mostrar os mercados certos.</p></div></div>
          <form className="mt-6" onSubmit={(event) => { event.preventDefault(); updateCity.mutate(); }}>
            <SelectField id="preferred-city" label="Cidade preferida" value={preferredCityId} onChange={(event) => setPreferredCityId(event.target.value)}><option value="">Nenhuma cidade definida</option>{cities.data?.content.map((city) => <option key={city.id} value={city.id}>{city.name}</option>)}</SelectField>
            <p className="mt-4 text-sm text-muted">Lojas favoritas: <strong className="text-foreground">{preferences.data?.favoriteStoreIds.length ?? 0}</strong></p>
            <NativeButton type="submit" className="mt-5" loading={updateCity.isPending}>Salvar cidade</NativeButton>
          </form>
          <PlanSection user={user} onChanged={async () => { await refreshUser(); await queryClient.invalidateQueries(); }} />
          <InlineError>{profileMessage}</InlineError>
        </section>
      </div>
      <SecuritySection hasPassword={user.hasPassword !== false} />
      <ExportDataSection />
      <DeleteAccountSection hasPassword={user.hasPassword !== false} />
    </>
  );
}

function AccountHeader({ user }: { user: User }) {
  return (
    <div className="flex items-center gap-4">
      <UserAvatar
        pictureUrl={user.pictureUrl}
        name={user.name}
        className="size-14 ring-2 ring-primary-soft ring-offset-2"
      />
      <div className="min-w-0">
        <h2 className="font-bold">Dados da conta</h2>
        <p className="text-sm text-muted">Seu nome e o e-mail usado para entrar.</p>
        {user.pictureUrl ? <p className="mt-1 inline-flex items-center gap-1.5 text-xs font-semibold text-muted"><GoogleIcon className="size-3.5" />Foto da sua conta Google</p> : null}
      </div>
    </div>
  );
}

function GoogleOnlyPassword() {
  return (
    <div className="grid content-start gap-3 rounded-lg border border-border p-4">
      <p className="inline-flex items-center gap-2 text-sm font-semibold"><GoogleIcon className="size-4" />Você entra com o Google</p>
      <p className="text-sm leading-6 text-muted">Sua conta ainda não tem senha. Se quiser entrar também com e-mail e senha, crie uma pelo link de redefinição que enviamos para o seu e-mail.</p>
      <NativeButton to="/recuperar-senha" variant="secondary" className="justify-self-start">Criar uma senha</NativeButton>
    </div>
  );
}

function SecuritySection({ hasPassword }: { hasPassword: boolean }) {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [confirmingLogout, setConfirmingLogout] = useState(false);
  const mismatch = Boolean(confirmation) && confirmation !== newPassword;
  const tooShort = Boolean(newPassword) && newPassword.length < 12;
  const changePassword = useMutation({
    mutationFn: () => authApi.changePassword(currentPassword, newPassword),
    onSuccess: () => {
      setCurrentPassword("");
      setNewPassword("");
      setConfirmation("");
      setMessage("Senha alterada. Os outros aparelhos saíram da conta; este continua conectado.");
    },
    onError: (error) => setMessage(error instanceof ApiError ? error.message : "Não foi possível alterar a senha."),
  });
  const logoutEverywhere = useMutation({
    mutationFn: authApi.logoutEverywhere,
    onSuccess: async () => {
      await logout().catch(() => undefined);
      navigate("/entrar", { replace: true });
    },
  });

  return (
    <section className="surface anim-trigger mt-6 p-5 sm:p-6">
      <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-lg bg-primary-soft text-primary"><KeyRound className="size-5" aria-hidden /></span><div><h2 className="font-bold">Senha e acesso</h2><p className="text-sm text-muted">Troque a senha ou saia da conta em todos os aparelhos.</p></div></div>
      <div className="mt-6 grid gap-8 lg:grid-cols-2">
        {hasPassword ? <form className="grid gap-4" onSubmit={(event) => { event.preventDefault(); setMessage(null); changePassword.mutate(); }}>
          <TextField id="current-password" label="Senha atual" type="password" autoComplete="current-password" value={currentPassword} maxLength={72} onChange={(event) => setCurrentPassword(event.target.value)} required />
          <TextField id="new-password" label="Nova senha" type="password" autoComplete="new-password" value={newPassword} maxLength={72} onChange={(event) => setNewPassword(event.target.value)} error={tooShort ? "Use pelo menos 12 caracteres." : undefined} required />
          <TextField id="new-password-confirmation" label="Repita a nova senha" type="password" autoComplete="new-password" value={confirmation} maxLength={72} onChange={(event) => setConfirmation(event.target.value)} error={mismatch ? "As senhas não são iguais." : undefined} required />
          <p className="text-xs leading-5 text-muted">Ao trocar a senha, os outros aparelhos saem da conta.</p>
          <InlineError>{changePassword.isError ? message : null}</InlineError>
          {changePassword.isSuccess && message ? <p className="rounded-lg bg-success-soft p-3 text-sm text-success" role="status">{message}</p> : null}
          <NativeButton type="submit" loading={changePassword.isPending} disabled={!currentPassword || newPassword.length < 12 || confirmation !== newPassword}>Alterar senha</NativeButton>
        </form> : <GoogleOnlyPassword />}
        <div>
          <h3 className="font-bold">Sair de todos os aparelhos</h3>
          <p className="mt-2 text-sm leading-6 text-muted">Encerra a conta em todos os celulares e computadores, inclusive neste. Use se perdeu um aparelho ou entrou num computador que não é seu.</p>
          <NativeButton type="button" variant="secondary" className="mt-4" onClick={() => { logoutEverywhere.reset(); setConfirmingLogout(true); }}><LogOut className="size-4" aria-hidden />Sair de todos os aparelhos</NativeButton>
        </div>
      </div>
      <ConfirmDialog open={confirmingLogout} onOpenChange={setConfirmingLogout} title="Sair de todos os aparelhos?" description="Você vai precisar entrar de novo em cada aparelho, inclusive neste." confirmLabel="Sair de todos" loading={logoutEverywhere.isPending} error={logoutEverywhere.error instanceof ApiError ? logoutEverywhere.error.message : logoutEverywhere.error ? "Não foi possível sair de todos os aparelhos." : undefined} onConfirm={() => logoutEverywhere.mutate()} />
    </section>
  );
}

function ExportDataSection() {
  const download = useMutation({
    mutationFn: authApi.exportData,
    onSuccess: (data) => {
      const file = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
      const link = document.createElement("a");
      link.href = URL.createObjectURL(file);
      link.download = `gomo-meus-dados-${new Date().toLocaleDateString("sv-SE")}.json`;
      link.click();
      // Alguns navegadores só começam o download depois que click() retorna.
      setTimeout(() => URL.revokeObjectURL(link.href), 1000);
    },
  });

  return (
    <section className="surface anim-trigger mt-6 p-5 sm:p-6">
      <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-lg bg-primary-soft text-primary"><Download className="size-5" aria-hidden /></span><div><h2 className="font-bold">Baixar meus dados</h2><p className="text-sm text-muted">Um arquivo com tudo o que o Gomo guarda sobre você: conta, listas, alertas, preços enviados e sessões abertas.</p></div></div>
      <NativeButton type="button" variant="secondary" className="mt-6" loading={download.isPending} onClick={() => download.mutate()}><Download className="size-4" aria-hidden />Baixar arquivo (JSON)</NativeButton>
      <InlineError>{download.error instanceof ApiError ? download.error.message : download.error ? "Não foi possível gerar o arquivo." : null}</InlineError>
    </section>
  );
}

function DeleteAccountSection({ hasPassword }: { hasPassword: boolean }) {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const [password, setPassword] = useState("");
  const [confirming, setConfirming] = useState(false);
  const deletion = useMutation({
    mutationFn: () => authApi.deleteAccount(hasPassword ? { password } : { confirmation: "EXCLUIR" }),
    onSuccess: async () => {
      await logout().catch(() => undefined);
      navigate("/", { replace: true });
    },
  });
  const error = deletion.error instanceof ApiError ? deletion.error.message : deletion.error ? "Não foi possível excluir a conta." : undefined;

  return (
    <section className="surface anim-trigger mt-6 border-danger/25 p-5 sm:p-6">
      <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-lg bg-danger-soft text-danger"><Trash2 className="size-5" aria-hidden /></span><div><h2 className="font-bold">Excluir conta</h2><p className="text-sm text-muted">Apaga na hora suas listas, alertas, preferências e sessões, e cancela a assinatura paga, se houver. Não dá para desfazer.</p></div></div>
      <form className="mt-6 grid gap-4 sm:max-w-md" onSubmit={(event) => { event.preventDefault(); deletion.reset(); setConfirming(true); }}>
        {hasPassword ? <TextField id="delete-password" label="Confirme com sua senha" type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /> : <TextField id="delete-confirmation" label="Digite EXCLUIR para confirmar" autoComplete="off" value={password} onChange={(event) => setPassword(event.target.value)} required />}
        <p className="text-xs leading-5 text-muted">Veja a <Link to="/privacidade" className="font-semibold text-primary hover:underline">Política de Privacidade</Link>.</p>
        <NativeButton type="submit" variant="danger" disabled={hasPassword ? !password : password.trim().toUpperCase() !== "EXCLUIR"}>Excluir minha conta</NativeButton>
      </form>
      <ConfirmDialog open={confirming} onOpenChange={setConfirming} title="Excluir sua conta?" description="Suas listas, alertas e preferências serão apagados agora. Você poderá criar uma conta nova depois, mas não recuperar esta." confirmLabel="Excluir conta" loading={deletion.isPending} error={error} onConfirm={() => deletion.mutate()} />
    </section>
  );
}

function PlanSection({ user, onChanged }: { user: User; onChanged: () => Promise<void> }) {
  const paid = user.premiumSource === "SUBSCRIPTION" && Boolean(user.paidUntil);
  const status = useQuery({ queryKey: ["subscription-status", user.id], queryFn: subscriptionApi.status, enabled: paid });
  const [confirmingCancel, setConfirmingCancel] = useState(false);
  const cancelSubscription = useMutation({
    mutationFn: subscriptionApi.cancelSubscription,
    onSuccess: async () => {
      setConfirmingCancel(false);
      await status.refetch();
      await onChanged();
    },
  });
  const formatDay = (value: string) => new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "long" }).format(new Date(value));
  const paidUntil = user.paidUntil ? formatDay(user.paidUntil) : null;
  const renews = Boolean(status.data?.renews);
  const oneTimePayment = Boolean(status.data && !status.data.renews && !status.data.checkoutRenews);

  return (
    <div className="mt-8 border-t border-border pt-6">
      <h3 className="font-bold">Plano</h3>
      <div className="mt-3">
        <StatusBadge tone={user.premium ? "success" : "neutral"}>
          {user.premium ? "Premium" : "Plano grátis"}
        </StatusBadge>
      </div>
      <p className="mt-3 text-sm leading-6 text-muted">
        {paid
          ? renews
            ? `Assinatura ativa, com renovação automática. Seu Premium está garantido até ${paidUntil}.`
            : oneTimePayment
              ? `Premium pago até ${paidUntil}, sem cobrança automática. Para continuar depois disso, renove por Pix ou cartão.`
              : `Assinatura cancelada, sem novas cobranças. Seu Premium continua até ${paidUntil}.`
          : user.premium
            ? "Sua conta tem todos os recursos do Premium."
            : "Compare os 3 mercados mais baratos, com 1 lista de até 10 produtos e 2 alertas."}
      </p>
      {paid && renews ? (
        <>
          <NativeButton variant="secondary" className="mt-4" onClick={() => { cancelSubscription.reset(); setConfirmingCancel(true); }}>
            Cancelar assinatura
          </NativeButton>
          <ConfirmDialog
            open={confirmingCancel}
            onOpenChange={setConfirmingCancel}
            title="Cancelar a assinatura?"
            description={`Não haverá novas cobranças. Você continua com o Premium até ${paidUntil}; depois a conta volta ao plano grátis, com suas listas preservadas.`}
            confirmLabel="Cancelar assinatura"
            loading={cancelSubscription.isPending}
            error={cancelSubscription.error?.message}
            onConfirm={() => cancelSubscription.mutate()}
          />
        </>
      ) : paid && oneTimePayment && status.data?.checkoutAvailable ? (
        <NativeButton to="/assinar?origem=perfil" className="mt-4">
          Renovar o Premium
        </NativeButton>
      ) : !user.premium ? (
        <NativeButton to="/assinar?origem=perfil" className="mt-4">
          Conhecer o Premium
        </NativeButton>
      ) : null}
    </div>
  );
}
