# Arquitectura Abonva

```mermaid
flowchart TB
  subgraph clients [Clientes]
    Android[Android Kotlin]
    Web[React Vite PWA]
    Swagger[Swagger UI]
  end

  subgraph api [abonva-api Spring Boot]
    Auth[Auth JWT + rate limit]
    Subs[Suscripciones / Cobros]
    Spaces[Espacios / Liquidación]
    Intel[Insights / Anomalías / Precio]
    AI[IA local + Gemini opt-in]
    Account[Export / Borrar cuenta]
    Flyway[Flyway V1+V2]
  end

  DB[(PostgreSQL)]
  Gemini[Google Gemini]

  Android --> Auth
  Web --> Auth
  Swagger --> api
  Auth --> DB
  Subs --> DB
  Spaces --> DB
  Intel --> DB
  Account --> DB
  Flyway --> DB
  AI -->|solo si aiConsent| Gemini
  AI --> DB
```

## Capas

| Capa | Responsabilidad |
|------|-----------------|
| Android / Web | UX, recordatorios locales, widget |
| API | Reglas de negocio, JWT, import CSV, guías de baja |
| PostgreSQL | Fuente de verdad; Flyway crea/valida esquema |
| Gemini | Opcional; requiere `preferences.aiConsent=true` |

## Despliegue (resumen)

1. API: Neon/Postgres + `SPRING_PROFILES_ACTIVE=prod` + secretos env → Render/Railway/Fly.
2. Web: `npm run build` → Netlify/Vercel/Cloudflare Pages (PWA).
3. Android: AAB en Play Console → prueba interna.
