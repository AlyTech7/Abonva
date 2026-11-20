import { describe, expect, it } from "vitest";

/** Formato € usado en el dashboard (misma regla que money() del panel). */
export function formatEuro(n: number, ghost = false): string {
  if (ghost) return "•••";
  return new Intl.NumberFormat("es-ES", {
    style: "currency",
    currency: "EUR",
    maximumFractionDigits: 2,
  }).format(n);
}

describe("formatEuro", () => {
  it("formatea euros en locale es-ES", () => {
    expect(formatEuro(12.5)).toMatch(/12[,.]50/);
  });

  it("oculta importes en modo fantasma", () => {
    expect(formatEuro(99, true)).toBe("•••");
  });
});
