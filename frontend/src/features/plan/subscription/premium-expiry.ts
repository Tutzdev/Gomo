const DAY_IN_MS = 24 * 60 * 60 * 1000;

export function daysUntil(paidUntil: string, now: number) {
  return Math.ceil((new Date(paidUntil).getTime() - now) / DAY_IN_MS);
}

export function expiryMessage(daysLeft: number) {
  if (daysLeft <= 0) return "Seu Premium vence hoje.";
  if (daysLeft === 1) return "Seu Premium vence amanhã.";
  return `Seu Premium vence em ${daysLeft} dias.`;
}
