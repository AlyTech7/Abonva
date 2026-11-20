# VALO

[![CI](https://github.com/AlyTech7/Valo/actions/workflows/ci.yml/badge.svg)](https://github.com/AlyTech7/Valo/actions/workflows/ci.yml)
![Coverage](https://img.shields.io/badge/coverage-34%25-yellow)

**Control inteligente de gastos recurrentes y suscripciones**  
Android + Panel Web + API Spring Boot + IA

> Ve el gasto antes de que cobren.

## Estructura

```
Valo/
├── valo-api/        Spring Boot 4 · JWT · JPA · PostgreSQL (Neon) · IA
├── valo-web/        React + Vite + TypeScript
├── valo-android/    Kotlin + ViewBinding + Material 3
├── docker-compose.yml   # Postgres local opcional
└── DESIGN.md
```

## Arranque rápido

### 0) Base de datos (PostgreSQL — Neon recomendado)

1. Crea un proyecto gratis en [Neon](https://console.neon.tech)
2. Copia la cadena **JDBC** (Connection details)
3. En PowerShell, antes de arrancar la API:

```powershell
$env:VALO_DB_URL="jdbc:postgresql://ep-XXXX.eu-central-1.aws.neon.tech/neondb?sslmode=require"
$env:VALO_DB_USER="neondb_owner"
$env:VALO_DB_PASSWORD="tu_password"
```

Plantilla: `valo-api/.env.example`. Alternativas: Supabase o `docker compose up -d` (Postgres local).

### 1) API

```powershell
cd valo-api
# local = secretos de desarrollo; demo = seed demo@valo.app (nunca en prod)
$env:SPRING_PROFILES_ACTIVE="local,demo"
.\gradlew.bat bootRun
```

- Health: http://localhost:8080/api/health
- Swagger: http://localhost:8080/swagger-ui.html
- En producción: define `VALO_JWT_SECRET` y `VALO_DB_PASSWORD`; **no** actives el perfil `demo`
- Tests + cobertura: `.\gradlew.bat test jacocoTestReport` (perfil `test` + H2)
- Arquitectura: `docs/ARCHITECTURE.md` · Publicar: `docs/PUBLISH.md`

### 2) Web

```bash
cd valo-web
npm install
npm run dev
```

Abre http://localhost:5173

### 3) Android

Abre `valo-android` en Android Studio (**Kotlin + ViewBinding + Material 3**, no Compose).  
Emulador: `http://10.0.2.2:8080`. Tras login programa avisos locales (WorkManager) X días antes de cada cobro.

## Credenciales demo (solo perfil `demo`)

El seed **no** corre sin `SPRING_PROFILES_ACTIVE` que incluya `demo`. Guion: `DEMO.md`.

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
| POST | `/api/spaces/{id}/accept` | Aceptar invitación al hogar |
| POST | `/api/spaces/{id}/decline` | Rechazar invitación |
| POST | `/api/import/bank-csv/preview` | Detectar cobros recurrentes en CSV |
| POST | `/api/import/bank-csv` | Alta automática desde extracto |
| POST | `/api/spaces/{id}/accept` | Aceptar invitación al hogar |
| POST | `/api/spaces/{id}/decline` | Rechazar invitación |
| POST | `/api/import/bank-csv/preview` | Detectar cobros recurrentes en CSV |
| POST | `/api/import/bank-csv` | Alta automática desde extracto |

### Gemini (opcional)

```powershell
$env:VALO_GEMINI_API_KEY="tu_clave"
cd valo-api
.\gradlew.bat bootRun
```

Sin clave, la IA usa motor local (la demo no se cae).

Guion de clase: ver `DEMO.md`.

## Stack

- Backend: Java 21 / Spring Boot 4 / Security JWT / JPA / PostgreSQL (Neon)
- Web: React 19 + TypeScript + Vite
- Android: Kotlin + ViewBinding + Material 3 + Retrofit

## Postgres opcional

```bash
docker compose up -d
```

Activa perfiles (`local,demo`) y define `VALO_DB_PASSWORD` / `VALO_JWT_SECRET`. Sin perfil activo la API no arranca.
