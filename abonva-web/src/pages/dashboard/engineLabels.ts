/** Etiqueta legible para el motor de IA devuelto por la API. */
export function engineHumanLabel(engine: string | null | undefined): string | null {
  if (!engine) return null;
  switch (engine) {
    case "gemini":
      return "Gemini";
    case "local":
      return "Motor local (sin enviar datos)";
    case "hybrid":
      return "Híbrido (cortes locales + resumen Gemini)";
    default:
      return engine;
  }
}