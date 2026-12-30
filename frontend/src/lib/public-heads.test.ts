import { describe, expect, it } from "vitest";
import { FAQ_HEAD, HOW_IT_WORKS_HEAD, PLANS_HEAD, PRIVACY_HEAD, TERMS_HEAD, landingHead } from "./public-heads";

const SITE_URL = "https://gomo.example.test";

describe("public heads", () => {
  it("gives every public page its own title, description and address", () => {
    const heads = [landingHead(SITE_URL), HOW_IT_WORKS_HEAD, PLANS_HEAD, FAQ_HEAD, TERMS_HEAD, PRIVACY_HEAD];

    for (const field of ["title", "description", "path"] as const) {
      expect(new Set(heads.map((head) => head[field])).size).toBe(heads.length);
    }
  });

  it("tells search engines the site is also known as Gomo Preços", () => {
    const structuredData = JSON.stringify(landingHead(SITE_URL).jsonLd);

    expect(structuredData).toContain('"alternateName":["Gomo Preços","gomo.example.test"]');
  });
});
