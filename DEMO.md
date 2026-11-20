# Guion demo Abonva (3 minutos)

## Antes

1. API: `$env:SPRING_PROFILES_ACTIVE="local,demo"; cd abonva-api; .\gradlew.bat bootRun`
2. Web: `cd abonva-web && npm run dev`
3. Abrir http://127.0.0.1:5173
4. Login: `demo@abonva.app` / `abonva1234` (solo existe con perfil `demo`)

## Minuto 1 — Problema y marca

- Landing: **Abonva** + “Ve el gasto antes de que cobren.”
- Timeline de cobros animada.
- Frase: “No es un listado: es una torre de control.”

## Minuto 2 — Radar real

- Entra al panel (nav: Radar → Suscripciones → Inteligencia → Hogar → Ajustes).
- En **Radar**: MoneyHero, señal de presupuesto, “Qué hacer ahora”, runway/peer.
- En **Suscripciones**: plantilla + lista + **importar extracto CSV**. En **Inteligencia**: watchlist + crisis/IA.
- Android: concede notificaciones; WorkManager avisa X días antes del cobro.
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

> “Abonva: Android + web + API Spring + previsión + anomalías + IA con fallback. Sin banco obligatorio. Listo para crecer a OCR, hogar y open banking.”

## Extra si preguntan

- Tablas: users, preferences, categories, payment_methods, subscriptions, price_history, charges, ai_interactions
- Gemini: variable `ABONVA_GEMINI_API_KEY` (si no hay clave, motor local)
- Android: carpeta `abonva-android` en Android Studio
- Android dispositivo físico: en `abonva-android/local.properties` añade `abonva.api.url=http://IP_DE_TU_PC:8080/`
- CORS LAN: opcional `ABONVA_CORS_ORIGINS` / `ABONVA_CORS_ORIGIN_PATTERNS` en la API
