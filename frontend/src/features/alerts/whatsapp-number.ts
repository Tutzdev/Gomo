const MOBILE_WITH_DDD = /^(?:55)?[1-9]{2}9\d{8}$/;

export function isMobileWithDdd(typed: string) {
  return MOBILE_WITH_DDD.test(typed.replace(/\D/g, ""));
}

export function formatWhatsAppNumber(international: string) {
  const digits = international.replace(/\D/g, "").slice(2);

  return `(${digits.slice(0, 2)}) ${digits.slice(2, 7)}-${digits.slice(7)}`;
}
