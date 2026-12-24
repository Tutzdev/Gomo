import { mkdir, readFile, rm, writeFile } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const frontendRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const distDirectory = path.join(frontendRoot, "dist");
const serverDirectory = path.join(frontendRoot, "build-ssr");
const pagesDirectory = path.join(distDirectory, "pages");
const EMPTY_ROOT = '<div id="root"></div>';
const CHARSET = '<meta charset="UTF-8" />';
const ENTRY_SCRIPT = '<script src="/entrada.js"></script>';

const { defaultHeadTags, renderPages } = await import(pathToFileURL(path.join(serverDirectory, "prerender.js")).href);
const shell = await readFile(path.join(distDirectory, "index.html"), "utf8");

requireOnce(shell, defaultHeadTags, "as tags padrão do head");
requireOnce(shell, EMPTY_ROOT, "o #root vazio");
requireOnce(shell, CHARSET, "a tag de charset");

await mkdir(pagesDirectory, { recursive: true });

for (const page of renderPages()) {
  const html = shell
    .replace(CHARSET, page.opensPanelWhenSignedIn ? `${CHARSET}\n    ${ENTRY_SCRIPT}` : CHARSET)
    .replace(defaultHeadTags, page.headTags)
    .replace(EMPTY_ROOT, `<div id="root">${page.body}</div>`);

  await writeFile(path.join(pagesDirectory, page.file), html);
  console.log(`prerender: dist/pages/${page.file}`);
}

await rm(serverDirectory, { recursive: true, force: true });

function requireOnce(html, fragment, description) {
  const occurrences = html.split(fragment).length - 1;

  if (occurrences !== 1) {
    throw new Error(`index.html precisa ter ${description} exatamente uma vez (achei ${occurrences}).`);
  }
}
