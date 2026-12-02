import { chromium } from "playwright";
import { copyFileSync, mkdirSync } from "fs";
import { dirname, join } from "path";
import { fileURLToPath } from "url";

const __dirname = dirname(fileURLToPath(import.meta.url));
const OUT = join(__dirname, "..", "..", "TFG", "assets");
mkdirSync(OUT, { recursive: true });

const BASE = "http://localhost:5173";
const VIEW = { width: 1440, height: 1100 };

async function shot(page, name) {
  const path = join(OUT, name);
  await page.waitForTimeout(500);
  await page.screenshot({ path, fullPage: false, animations: "disabled" });
  console.log("OK", name);
}

async function main() {
  const browser = await chromium.launch({ headless: true });
  const context = await browser.newContext({
    viewport: VIEW,
    deviceScaleFactor: 1,
  });
  const page = await context.newPage();

  await page.goto(`${BASE}/`, { waitUntil: "networkidle" });
  await shot(page, "proto_web_landing.png");

  await page.goto(`${BASE}/login`, { waitUntil: "networkidle" });
  // clear session if redirected
  if (page.url().includes("/app")) {
    await page.evaluate(() => localStorage.clear());
    await page.goto(`${BASE}/login`, { waitUntil: "networkidle" });
  }
  await shot(page, "proto_web_login.png");

  await page.fill('input[type="email"], input[name="email"], input', "demo@abonva.app");
  const inputs = page.locator("input");
  const count = await inputs.count();
  if (count >= 2) {
    await inputs.nth(0).fill("demo@abonva.app");
    await inputs.nth(1).fill("abonva1234");
  }
  await page.getByRole("button", { name: /entrar/i }).click();
  await page.waitForURL("**/app**", { timeout: 15000 });
  await page.waitForFunction(
    () => !document.body.innerText.includes("Sincronizando"),
    null,
    { timeout: 20000 },
  );
  await page.waitForTimeout(800);

  const sections = [
    ["Radar", "proto_web_radar.png"],
    ["Suscripciones", "proto_web_subs.png"],
    ["Inteligencia", "proto_web_intel.png"],
    ["Hogar", "proto_web_hogar.png"],
    ["Ajustes", "proto_web_ajustes.png"],
  ];

  for (const [label, file] of sections) {
    await page.getByRole("button", { name: new RegExp(label, "i") }).first().click();
    await page.waitForTimeout(700);
    // ensure no horizontal overflow
    const overflow = await page.evaluate(
      () => document.documentElement.scrollWidth > window.innerWidth + 1,
    );
    if (overflow) console.warn("OVERFLOW", file);
    await shot(page, file);
  }

  // also copy to Valo-main if present
  try {
    const valoAssets = join(__dirname, "..", "Valo-main", "assets");
    mkdirSync(valoAssets, { recursive: true });
    for (const f of [
      "proto_web_landing.png",
      "proto_web_login.png",
      "proto_web_radar.png",
      "proto_web_subs.png",
      "proto_web_intel.png",
      "proto_web_hogar.png",
      "proto_web_ajustes.png",
    ]) {
      copyFileSync(join(OUT, f), join(valoAssets, f));
    }
  } catch {}

  await browser.close();
  console.log("DONE");
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});
