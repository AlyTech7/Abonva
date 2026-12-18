# Demo Abonva (perfil `local,demo`)

## Arranque

1. Postgres: `docker compose up -d` (puerto host **5433**).
2. API:
   ```powershell
   cd abonva-api
   $env:SPRING_PROFILES_ACTIVE="local,demo"
   $env:ABONVA_DB_URL="jdbc:postgresql://localhost:5433/abonva"
   $env:ABONVA_DB_USER="abonva"
   $env:ABONVA_DB_PASSWORD="abonva_secret"
   .\gradlew.bat bootRun
   ```
3. Web: `cd abonva-web && npm run dev` → http://localhost:5173
4. Android: emulador → API `http://10.0.2.2:8080`

## Credenciales seed

| Usuario | Password |
|---------|----------|
| `demo@abonva.app` | `abonva1234` |
| `piso@abonva.app` | `abonva1234` |

Health: http://localhost:8080/api/health  
Swagger (local): http://localhost:8080/swagger-ui.html

**Nunca** actives el perfil `demo` en producción.
