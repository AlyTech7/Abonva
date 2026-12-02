import { describe, expect, it } from "vitest";
import { euro, money } from "./format";

describe("format money helpers", () => {
  it("formatea euros en locale es-ES", () => {
    expect(euro(12.5)).toMatch(/12[,.]50/);
  });

  it("oculta importes en modo fantasma", () => {
    expect(money(99, true)).toBe("••• €");
    expect(money(99, false)).toMatch(/99/);
  });
});
