import path from "node:path";
import { fileURLToPath, URL } from "node:url";
import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { defineConfig, loadEnv, type Plugin } from "vite";
import { BRAND, formatCurrency } from "./src/lib/brand";
import { DEFAULT_HEAD, headTags, normalizeSiteUrl } from "./src/lib/seo-head";

const frontendRoot = fileURLToPath(new URL(".", import.meta.url));
const repositoryRoot = path.resolve(frontendRoot, "..");

export default defineConfig(({ mode, isSsrBuild }) => {
  const siteUrl = normalizeSiteUrl(loadEnv(mode, frontendRoot, "VITE_").VITE_SITE_URL);
  return {
    plugins: [react(), tailwindcss(), defaultHead(siteUrl), robotsTxt(siteUrl), llmsTxt(siteUrl)],
    resolve: {
      alias: {
        "@": fileURLToPath(new URL("./src", import.meta.url)),
      },
    },
    server: {
      fs: {
        allow: [repositoryRoot],
      },
    },
    build: {
      rollupOptions: {
        output: isSsrBuild ? {} : { manualChunks: vendorChunk },
      },
    },
  };
});

const VENDOR_CHUNKS: Record<string, string[]> = {
  react: ["react", "react-dom", "scheduler", "react-router", "react-router-dom"],
  query: ["@tanstack/query-core", "@tanstack/react-query"],
};

function vendorChunk(id: string) {
  const packageName = packageOf(id);

  if (!packageName) {return undefined;}

  return Object.keys(VENDOR_CHUNKS).find((chunk) => VENDOR_CHUNKS[chunk].includes(packageName));
}

function packageOf(id: string) {
  const start = id.lastIndexOf("node_modules/");

  if (start < 0) {return null;}

  const [scopeOrName, name] = id.slice(start + "node_modules/".length).split("/");

  return scopeOrName.startsWith("@") ? `${scopeOrName}/${name}` : scopeOrName;
}

/**
 * As tags que o Google, o WhatsApp e o Facebook leem sem rodar JavaScript. O index.html é a casca de todas as rotas
 * do app, então leva só o título e a descrição padrão, sem canonical: cada página pública troca este bloco pelo
 * seu (scripts/prerender.mjs e o PublicPageController do backend).
 */
function defaultHead(siteUrl: string | null): Plugin {
  return {
    name: "gomo-default-head",
    transformIndexHtml(html) {
      return html.replace(/\s*<\/head>/, `\n    ${headTags(DEFAULT_HEAD, siteUrl)}\n  </head>`);
    },
  };
}

function robotsTxt(siteUrl: string | null): Plugin {
  const lines = [
    "User-agent: *",
    "Disallow: /app",
    "Disallow: /api/",
    "Allow: /api/v1/sitemap.xml",
    "Allow: /api/v1/catalog/items/",
    "Allow: /api/v1/stores?",
    "Allow: /api/v1/cities?",
    "Allow: /api/v1/deals?",
    ...(siteUrl ? ["", `Sitemap: ${siteUrl}/sitemap.xml`] : []),
  ];
  return textFile("robots.txt", `${lines.join("\n")}\n`);
}

function llmsTxt(siteUrl: string | null): Plugin {
  const site = siteUrl ?? "";
  const content = `# Gomo

> Comparador de preços de supermercado. Você monta a lista de compras e o Gomo mostra em qual mercado ela sai mais barata.

Os preços vêm dos sites dos próprios supermercados e são coletados até 3 vezes ao dia. Cada preço mostra quando foi visto, e só entram na comparação as lojas com preço atual para o produto. O Gomo não vende produtos: confira o preço no mercado antes de comprar.

## Páginas públicas

- [Início](${site}/): como funciona, planos e perguntas frequentes, com as cidades atendidas
- [Ofertas da semana](${site}/ofertas): o que está abaixo do preço de sempre em cada mercado agora
- [Preço de cada produto](${site}/sitemap.xml): uma página por produto em /precos, com o preço atual em cada mercado

## Planos

- Grátis: os 3 mercados mais baratos de cada produto, 1 lista de até 10 itens e 2 alertas de preço.
- Premium: todos os mercados, listas ilimitadas, rota da compra e histórico de 90 dias. ${formatCurrency(BRAND.monthlyPrice)} por mês ou ${formatCurrency(BRAND.annualPrice)} por ano, sem fidelidade.

## Termos

- [Termos de Uso](${site}/termos)
- [Política de Privacidade](${site}/privacidade)
`;
  return textFile("llms.txt", content);
}

function textFile(fileName: string, content: string): Plugin {
  return {
    name: `gomo-${fileName}`,
    configureServer(server) {
      server.middlewares.use(`/${fileName}`, (_request, response) => {
        response.setHeader("Content-Type", "text/plain; charset=utf-8");
        response.end(content);
      });
    },
    generateBundle() {
      this.emitFile({ type: "asset", fileName, source: content });
    },
  };
}
