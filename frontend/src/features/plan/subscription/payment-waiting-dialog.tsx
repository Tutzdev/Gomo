import * as Dialog from "@radix-ui/react-dialog";
import { NativeButton } from "@/components/ui/native-button";
import type { CheckoutAction } from "./use-checkout-action";

export function PaymentWaitingDialog({ checkout }: { checkout: CheckoutAction }) {
  if (!checkout.available) return null;

  return (
    <Dialog.Root open={checkout.waiting} onOpenChange={(open) => {if (!open) {checkout.cancel();}}}>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/45" />
        <Dialog.Content
          className="fixed left-1/2 top-1/2 z-50 w-[min(92vw,26rem)] -translate-x-1/2 -translate-y-1/2 rounded-xl border border-border bg-white p-6 text-center shadow-2xl focus:outline-none"
          onPointerDownOutside={(event) => event.preventDefault()}
        >
          <Dialog.Title className="text-xl font-bold">Esperando o seu pagamento</Dialog.Title>
          <Dialog.Description className="mt-2 leading-7 text-muted">
            Pague na aba do Mercado Pago que acabou de abrir. Assim que o pagamento for aprovado, você volta para cá automaticamente.
          </Dialog.Description>
          <div className="mt-6 grid gap-2">
            <NativeButton onClick={checkout.reopen}>Abrir o pagamento de novo</NativeButton>
            <Dialog.Close asChild><NativeButton variant="secondary">Cancelar</NativeButton></Dialog.Close>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  );
}
