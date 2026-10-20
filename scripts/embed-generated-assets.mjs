import { readFile, writeFile } from "node:fs/promises";
import path from "node:path";

const htmlPath = path.resolve("korean-sign-learning-prototype.html");
let html = await readFile(htmlPath, "utf8");

const extensions = new Map([
  [".jpg", "image/jpeg"],
  [".mp3", "audio/mpeg"],
]);

const references = [...html.matchAll(/"(assets\/(?:generated\/travel|audio\/typecast)\/[^\"]+\.(?:jpg|mp3))"/g)].map((match) => match[1]);

for (const reference of references) {
  const bytes = await readFile(path.resolve(reference));
  const mime = extensions.get(path.extname(reference));
  html = html.replaceAll(`"${reference}"`, `"data:${mime};base64,${bytes.toString("base64")}"`);
}

await writeFile(htmlPath, html, "utf8");
console.log(`Embedded ${references.length} generated assets`);

