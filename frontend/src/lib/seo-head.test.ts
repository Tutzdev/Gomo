import { describe, expect, it } from "vitest";
import { DEFAULT_HEAD, headTags, normalizeSiteUrl } from "./seo-head";

describe("headTags", () => {
  it("writes the canonical, the share image and the structured data when the site address is known", () => {
    const html = headTags({ ...DEFAULT_HEAD, path: "/", jsonLd: { name: "Gomo" } }, "https://gomo.example.test");

    expect(html).toContain('<link rel="canonical" href="https://gomo.example.test/">');
    expect(html).toContain('<meta property="og:image" content="https://gomo.example.test/og-image.png">');
    expect(html).toContain('<script type="application/ld+json" data-page-meta="">{"name":"Gomo"}</script>');
    expect(html).not.toContain('name="robots"');
  });

  it("leaves the canonical out of the app shell, which serves every route", () => {
    const html = headTags(DEFAULT_HEAD, "https://gomo.example.test");

    expect(html).not.toContain("canonical");
    expect(html).not.toContain("og:url");
  });

  it("escapes quotes in attributes and closing tags in the structured data", () => {
    const html = headTags(
      { title: 'Biscoito "Maria"', description: "a < b", noIndex: true, jsonLd: { name: "</script><script>" } },
      null,
    );

    expect(html).toContain("<title>Biscoito &quot;Maria&quot;</title>");
    expect(html).toContain('content="a &lt; b"');
    expect(html).toContain('<meta name="robots" content="noindex">');
    expect(html).not.toContain("</script><script>");
  });

  it("trims the site address and its trailing slashes", () => {
    expect(normalizeSiteUrl(" https://gomo.example.test/// ")).toBe("https://gomo.example.test");
    expect(normalizeSiteUrl("  ")).toBeNull();
    expect(normalizeSiteUrl(undefined)).toBeNull();
  });
});
