# Guion demo Valo (3 minutos)

## Antes

1. API en marcha: `cd valo-api && .\gradlew.bat bootRun`
2. Web: `cd valo-web && npm run dev`
3. Abrir http://127.0.0.1:5173
4. Login: `demo@valo.app` / `valo1234`

## Minuto 1 — Problema y marca

- Landing: **VALO** + “Ve el gasto antes de que cobren.”
- Timeline de cobros animada.
- Frase: “No es un listado: es una torre de control.”

## Minuto 2 — Radar real

- Entra al panel (nav: Radar → Suscripciones → Inteligencia → Hogar → Ajustes).
- En **Radar**: MoneyHero, señal de presupuesto, “Qué hacer ahora”, runway/peer.
- En **Suscripciones**: plantilla + lista. En **Inteligencia**: watchlist + crisis/IA.
- En Radar: MoneyHero + digest + timeline de cobros (el resto en “Más señales”).
- Cambia **presupuesto**, descarga **CSV/Informe**.
- Muestra **Espacios** (Personal + Piso Centro; invita con email del segundo usuario seed).
- En **Inteligencia**: anomalías, watchlist y CutCards.


## Minuto 3 — IA + decisión

1. Mira **Alertas** (cobros en ventana de aviso).
2. Pulsa **Plan de choque** (modo crisis) → acciones ordenadas.
3. **¿Qué puedo cortar?** + **Simular corte**.
4. Chat: “¿cuánto gasto en streaming?”
5. (Opcional) Parser: pega factura Netflix → Extraer → Añadir.

## Cierre (15 s)

> “Valo: Android + web + API Spring + previsión + anomalías + IA con fallback. Sin banco obligatorio. Listo para crecer a OCR, hogar y open banking.”

## Extra si preguntan

- Tablas: users, preferences, categories, payment_methods, subscriptions, price_history, charges, ai_interactions
- Gemini: variable `VALO_GEMINI_API_KEY` (si no hay clave, motor local)
- Android: carpeta `valo-android` en Android Studio
