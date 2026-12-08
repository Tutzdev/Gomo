import { describe, expect, it } from "vitest";
import { daysUntil, expiryMessage } from "./premium-expiry";

const NOW = Date.parse("2026-12-08T12:00:00Z");

describe("aviso de vencimento do Premium", () => {
  it("conta os dias que faltam arredondando para cima", () => {
    expect(daysUntil("2026-12-13T11:00:00Z", NOW)).toBe(5);
    expect(daysUntil("2026-12-08T18:00:00Z", NOW)).toBe(1);
  });

  it("diz hoje, amanhã ou quantos dias faltam", () => {
    expect(expiryMessage(0)).toBe("Seu Premium vence hoje.");
    expect(expiryMessage(1)).toBe("Seu Premium vence amanhã.");
    expect(expiryMessage(4)).toBe("Seu Premium vence em 4 dias.");
  });
});
