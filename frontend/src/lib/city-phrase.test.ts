import { describe, expect, it } from "vitest";
import { inCityPhrase, ofCityPhrase } from "./city-phrase";

describe("cidade no meio da frase", () => {
  it("usa o artigo só na cidade que pede", () => {
    expect(inCityPhrase("Rio de Janeiro")).toBe(" no Rio de Janeiro");
    expect(ofCityPhrase("Rio de Janeiro")).toBe(" do Rio de Janeiro");
    expect(inCityPhrase("Volta Redonda")).toBe(" em Volta Redonda");
    expect(ofCityPhrase("Volta Redonda")).toBe(" de Volta Redonda");
  });

  it("some quando a cidade ainda não é conhecida", () => {
    expect(inCityPhrase(null)).toBe("");
    expect(ofCityPhrase(undefined)).toBe("");
  });
});
