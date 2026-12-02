# Abonva — Dossier completo

## Visión

Copiloto financiero multiplataforma para suscripciones: previsión, alertas, score de salud y recortes con IA.

## Qué hay implementado (v1.2 — Signal Finance polish)

- Design system aplicado: tokens spacing/radius, reduced-motion, sin demos en UI
- Web Radar a 3 bloques + more-signals; labels ES; menús de fila
- Landing 2 actos + auth split; JWT/H2 por env
- Android: tipografía Google Fonts, tabs Radar/Subs/Intel/Hogar/Ajustes, contraste CTA
- API toolchain Java 21 (compatible con JDK local)

## Qué hay implementado (v1.1)

- Plantillas de alta rápida (`/api/templates` + apply)
- Runway de presupuesto (`/api/runway`)
- Benchmark vs peer hogar (`/api/benchmark`)
- Web: chips de plantillas, runway + peer
- Android: runway, benchmark y catálogo de plantillas

## Histórico v1.0

- Digest semanal ejecutivo (`/api/digest`)
- Watchlist de corte con cancelScore (`/api/watchlist`)
- Meta de ahorro + progreso (`/api/savings-goal`, preferencias)
- Web: digest, meta editable, watchlist ranking
- Android: digest, meta y watchlist en Home

## Histórico v0.9

- Curva de renovaciones / outflow acumulado (`/api/analytics/renewals`)
- Share de gasto por categoría (`/api/analytics/categories`)
- Recordatorios inteligentes: trial, anual, peso en presupuesto, cobro inminente
- Web: barras de renovación + share + lista de recordatorios
- Android: renovaciones, categorías y recordatorios en Home

## Histórico v0.8

- Fijar suscripciones (pin) con orden prioritario en listado
- Calendario mensual de cobros (`/api/calendar`)
- Desglose del health score (`/api/health-breakdown`)
- Web: imprimir informe, calendario, pin en tabla
- Android: calendario + factores de salud en Home

## Histórico v0.7

- Feed de actividad (altas, estados, pagos, bulk)
- Pausar en lote las seleccionadas
- Marcar cobro pagado avanza próxima fecha + crea siguiente cobro
- Toasts de éxito en web
- Android: insights + actividad

## Histórico v0.6

- Cobros: listado + marcar como pagado
- Historial de precios por suscripción
- Insights: oportunidad de pasar a plan anual
- Filtros web (texto / estado / categoría)
- Android: pausar desde pasos del modo crisis

## Histórico v0.5

- Pausar / activar / cancelar suscripciones
- Liquidación de espacios HOME (quién debe a quién)
- Modo pánico (oculta importes) + días de alerta editables
- Android: chat IA + espacios
- Tests unitarios MoneyMath

## Histórico v0.4

- Modo crisis: plan de choque ordenado por dolor/ahorro
- Alertas de cobro según `alertDaysBefore`
- Android: alertas + anomalías + crisis + recomendaciones

## Histórico v0.3

- Espacios hogar (Personal/HOME) + miembros + % reparto
- Preferencias editables (presupuesto, alertas)
- Export CSV + informe TXT
- Usuario demo extra: `piso@abonva.app` / `abonva1234`

## Histórico v0.2

### API (`abonva-api`)
- Auth JWT (registro/login)
- Entidades: users, preferences, categories, payment_methods, subscriptions, price_history, charges, ai_interactions
- Dashboard: gasto mensual/anual, presupuesto, health score, timeline, forecast 30/90/365
- CRUD suscripciones
- Anomalías: duplicados, solapes, trials, presupuesto, alto coste
- Simulador de cancelación (ahorro mes/año)
- Parser de factura (texto → suscripción)
- IA: recommend-cuts + chat (Gemini si hay `ABONVA_GEMINI_API_KEY`, si no fallback local)
- Seed demo: `demo@abonva.app` / `abonva1234`

### Web (`abonva-web`)
- Landing Signal Finance
- Login/Registro
- Panel: MoneyHero, SignalBar, timeline, previsión, anomalías, alta rápida, parser, simulación, copiloto IA

### Android (`abonva-android`)
- Tema Abonva
- Login + Home con score, timeline y botón IA
- Retrofit → misma API

## Roadmap

v3 OCR imagen real · informes narrativos · espacios hogar  
v4 roles · modo crisis · open banking opcional · webhooks
