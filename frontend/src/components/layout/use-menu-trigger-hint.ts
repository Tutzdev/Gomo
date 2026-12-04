import { useRef, type FocusEvent } from "react";

export function useMenuTriggerHint() {
  const returningFocus = useRef(false);

  const onCloseAutoFocus = () => {
    returningFocus.current = true;

    queueMicrotask(() => {
      returningFocus.current = false;
    });
  };

  const onTriggerFocus = (event: FocusEvent) => {
    if (returningFocus.current) {event.preventDefault();}
  };

  return { onCloseAutoFocus, onTriggerFocus };
}
