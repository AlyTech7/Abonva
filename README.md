# VALO

**Control inteligente de gastos recurrentes y suscripciones**  
Android + Panel Web + API Spring Boot + IA

> Ve el gasto antes de que cobren.

## Estructura

```
Valo/
├── valo-api/        Spring Boot 4 · JWT · JPA · H2 · IA
├── valo-web/        React + Vite + TypeScript (Signal Finance)
├── valo-android/    Kotlin + Jetpack Compose
├── docker-compose.yml
└── DESIGN.md
```

## Arranque rápido

### 1) API

```bash
cd valo-api
.\gradlew.bat bootRun
```

- Health: http://localhost:8080/api/health
- H2 console (opcional): `$env:VALO_H2_CONSOLE="true"` antes de `bootRun`  
  http://localhost:8080/h2-console · JDBC `jdbc:h2:file:./data/valo` · user `sa` · password vacío
- JWT: sobreescribe con `$env:VALO_JWT_SECRET="…"` en producción

### 2) Web

```bash
cd valo-web
npm install
npm run dev
```

Abre http://localhost:5173

### 3) Android

Abre `valo-android` en Android Studio. Emulador usa `http://10.0.2.2:8080`.

## Credenciales demo (solo docs / seed)

No aparecen en la UI. Guion oral: ver `DEMO.md`.

| Campo | Valor |
|-------|--------|
| Email | `demo@valo.app` |
| Password | `valo1234` |
| Segundo user (hogar) | `piso@valo.app` / `valo1234` |

## API principal

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/register` | Registro |
| GET | `/api/dashboard` | Previsión, score, timeline |
| GET | `/api/subscriptions` | Listado |
| POST | `/api/subscriptions` | Alta |
| GET | `/api/anomalies` | Detección de anomalías |
| POST | `/api/simulate/cancel` | Simulador de recortes |
| POST | `/api/ai/recommend-cuts` | Recortes IA |
| POST | `/api/ai/chat` | Chat copiloto (Gemini o local) |
| POST | `/api/ai/parse-invoice` | Extrae datos de texto de factura |
| GET | `/api/spaces` | Espacios (Personal / HOME) |
| POST | `/api/spaces` | Crear espacio |
| POST | `/api/spaces/{id}/members` | Invitar miembro |
| GET/PUT | `/api/preferences` | Presupuesto y alertas |
| GET | `/api/export/subscriptions.csv` | Export CSV |
| GET | `/api/export/report.txt` | Informe de gasto |
| GET | `/api/alerts` | Alertas de cobro próximas |
| POST | `/api/crisis/plan` | Plan de choque (modo crisis) |
| POST | `/api/subscriptions/{id}/pause` | Pausar |
| POST | `/api/subscriptions/{id}/activate` | Reactivar |
| POST | `/api/subscriptions/{id}/cancel` | Cancelar |
| GET | `/api/spaces/{id}/settlement` | Liquidación del hogar |
| GET | `/api/charges` | Listado de cobros |
| POST | `/api/charges/{id}/paid` | Marcar cobro pagado |
| GET | `/api/subscriptions/{id}/price-history` | Historial de precios |
| GET | `/api/insights` | Oportunidades plan anual |
| GET | `/api/activity` | Feed de actividad reciente |
| POST | `/api/subscriptions/bulk-pause` | Pausar varias a la vez |
| POST | `/api/subscriptions/{id}/pin` | Fijar / desfijar |
| GET | `/api/calendar` | Calendario de cobros del mes |
| GET | `/api/health-breakdown` | Factores del health score |
| GET | `/api/analytics/renewals` | Curva de renovaciones (días) |
| GET | `/api/analytics/categories` | % gasto por categoría |
| GET | `/api/reminders` | Recordatorios inteligentes |
| GET | `/api/digest` | Digest semanal |
| GET | `/api/watchlist` | Candidatos a cortar (score) |
| GET | `/api/savings-goal` | Meta de ahorro y progreso |
| GET | `/api/templates` | Catálogo de plantillas |
| POST | `/api/templates/{code}/apply` | Alta desde plantilla |
| GET | `/api/runway` | Días de margen vs presupuesto |
| GET | `/api/benchmark` | Comparativa vs peer |

### Gemini (opcional)

```powershell
$env:VALO_GEMINI_API_KEY="tu_clave"
cd valo-api
.\gradlew.bat bootRun
```

Sin clave, la IA usa motor local (la demo no se cae).

Guion de clase: ver `DEMO.md`.

## Stack

- Backend: Java 21 / Spring Boot 4 / Security JWT / JPA / H2 (Postgres listo en Docker)
- Web: React 19 + TypeScript + Vite
- Android: Kotlin + Compose + Retrofit

## Postgres opcional

```bash
docker compose up -d
```

Luego configura el profile Postgres en `application-postgres.properties` (siguiente iteración).
