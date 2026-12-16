import { describe, expect, it } from "vitest";
import { engineHumanLabel } from "./engineLabels";

describe("engineHumanLabel", () => {
  it("etiqueta motores conocidos", () => {
    expect(engineHumanLabel("local")).toMatch(/local/i);
    expect(engineHumanLabel("gemini")).toMatch(/Gemini/i);
    expect(engineHumanLabel("hybrid")).toMatch(/[Hh]íbrido|[Hh]ibrido|local/i);
  });

  it("tolera null/undefined", () => {
    expect(engineHumanLabel(null)).toBeNull();
    expect(engineHumanLabel(undefined)).toBeNull();
  });
});
