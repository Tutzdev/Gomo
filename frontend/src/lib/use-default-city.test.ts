import { describe, expect, it } from "vitest";
import { busiestCityId } from "./use-default-city";

describe("busiestCityId", () => {
  it("picks the city with the most markets with current prices", () => {
    const stores = [
      { cityId: "barra-mansa", priceStatus: "CURRENT" as const },
      { cityId: "volta-redonda", priceStatus: "CURRENT" as const },
      { cityId: "barra-mansa", priceStatus: "OUTDATED" as const },
      { cityId: "volta-redonda", priceStatus: "CURRENT" as const },
    ];

    expect(busiestCityId(stores)).toBe("volta-redonda");
  });

  it("falls back to the first store's city when no market has current prices", () => {
    expect(busiestCityId([{ cityId: "resende", priceStatus: "OUTDATED" }])).toBe("resende");
  });

  it("returns nothing while the stores have not loaded", () => {
    expect(busiestCityId([])).toBe("");
  });
});
