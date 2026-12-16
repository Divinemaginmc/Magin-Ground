import { cp, copyFile, mkdir, rm } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const webRoot = path.join(repoRoot, "mobile-app", "app", "src", "main", "assets", "www");

await rm(webRoot, { recursive: true, force: true });
await mkdir(webRoot, { recursive: true });

for (const file of ["index.html", "styles.css", "app.js"]) {
  await copyFile(path.join(repoRoot, file), path.join(webRoot, file));
}

await cp(path.join(repoRoot, "assets"), path.join(webRoot, "assets"), { recursive: true });

console.log(`Prepared offline library web assets at ${path.relative(repoRoot, webRoot)}`);
