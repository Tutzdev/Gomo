import { describe, expect, it } from "vitest";
import { tokenFromHash } from "./token-from-hash";

describe("tokenFromHash", () => {
  it("lê o código depois do #", () => {
    expect(tokenFromHash("#abc_DEF-123")).toBe("abc_DEF-123");
  });

  it("trata link incompleto ou quebrado como sem código", () => {
    expect(tokenFromHash("")).toBe("");
    expect(tokenFromHash("#")).toBe("");
    expect(tokenFromHash("#%E0%A4%A")).toBe("");
  });
});
