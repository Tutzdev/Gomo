import { describe, expect, it } from "vitest";
import { cameBackFromGoogle, googleErrorMessage, googleStartPath } from "@/features/auth/google-sign-in";

describe("googleStartPath", () => {
  it("sends the user back to the login page marked as a Google return", () => {
    const path = googleStartPath("/app/listas");
    const next = new URLSearchParams(path.split("?")[1]).get("next");

    expect(path.startsWith("/auth/google/start?")).toBe(true);
    expect(next).toBe("/entrar?via=google&depois=%2Fapp%2Flistas");
  });

  it("keeps the destination query inside the return address", () => {
    const next = new URLSearchParams(googleStartPath("/app?cidade=vr&x=1").split("?")[1]).get("next") ?? "";
    const back = new URLSearchParams(next.split("?")[1]);

    expect(back.get("depois")).toBe("/app?cidade=vr&x=1");
  });
});

describe("googleErrorMessage", () => {
  it("explains a failed Google sign in", () => {
    expect(googleErrorMessage("google")).toContain("Não foi possível entrar com o Google");
  });

  it("tells the user the sign in was cancelled", () => {
    expect(googleErrorMessage("google-cancelado")).toBe("O login com o Google foi cancelado.");
  });

  it("ignores unknown or missing codes", () => {
    expect(googleErrorMessage("outro")).toBeNull();
    expect(googleErrorMessage(null)).toBeNull();
  });
});

describe("cameBackFromGoogle", () => {
  it("recognizes the Google return flag", () => {
    expect(cameBackFromGoogle(new URLSearchParams("via=google&depois=/app"))).toBe(true);
    expect(cameBackFromGoogle(new URLSearchParams("depois=/app"))).toBe(false);
  });
});
