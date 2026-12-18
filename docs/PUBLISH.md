# Publicar Abonva (producción)

Checklist end-to-end. El código ya usa perfil `prod`, Flyway y clientes HTTPS; falta provisionar hosting y secretos.

## 0) Prerrequisitos

- Cuenta [Neon](https://console.neon.tech) (o Postgres gestionado)
- PaaS API: Railway / Render / Fly.io (soporta el `abonva-api/Dockerfile`)
- Hosting estático: Netlify / Vercel / Cloudflare Pages
- (Opcional) Google Cloud OAuth — ver `docs/GOOGLE_SIGNIN_SETUP.md`
- (Opcional) `ABONVA_GEMINI_API_KEY`

## 1) API

### Variables obligatorias

| Variable | Ejemplo |
|----------|---------|
| `SPRING_PROFILES_ACTIVE` | `prod` (el Dockerfile ya lo fija) |
| `ABONVA_DB_URL` | `jdbc:postgresql://…/neondb?sslmode=require` |
| `ABONVA_DB_USER` | usuario Neon |
| `ABONVA_DB_PASSWORD` | fuerte (no `abonva_secret`) |
| `ABONVA_JWT_SECRET` | ≥32 chars, único de prod |
| `ABONVA_CORS_ORIGINS` | `https://tu-front.vercel.app` (coma-separados) |

### Recomendadas

| Variable | Uso |
|----------|-----|
| `ABONVA_GOOGLE_CLIENT_IDS` | Client IDs Web+Android (Google Sign-In) |
| `ABONVA_GEMINI_API_KEY` | IA Gemini (si no, motor local) |

### Despliegue

1. Crea proyecto Postgres (Neon) y copia JDBC.
2. Despliega imagen desde `abonva-api/Dockerfile`.
3. **No** actives perfil `demo`.
4. Verifica: `https://TU_API/api/health` → `{"status":"UP",…}`
5. Flyway aplica V1–V3 al arrancar (`ddl-auto=validate`).

## 2) Web (PWA)

```bash
cd abonva-web
# Obligatorias en build de producción:
export VITE_API_URL="https://TU_API"
export VITE_GOOGLE_CLIENT_ID="….apps.googleusercontent.com"   # si usas Google
npm ci && npm run build
```

Sube `dist/` al hosting estático. Sin `VITE_API_URL` el bundle de prod **falla a propósito** (evita apuntar a `:8080` por error).

Añade el origen del front en `ABONVA_CORS_ORIGINS` de la API.

## 3) Android (Play — prueba interna)

1. En `abonva-android/local.properties` (gitignored):

```properties
sdk.dir=…
abonva.api.url.release=https://TU_API/
abonva.google.web.client.id=….apps.googleusercontent.com
# Opcional firma (ver abajo):
# abonva.keystore.path=C\:\\ruta\\abonva-release.jks
# abonva.keystore.password=…
# abonva.key.alias=abonva
# abonva.key.password=…
```

2. Genera keystore una vez (no lo subas al repo):

```powershell
keytool -genkeypair -v -keystore abonva-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias abonva
```

3. Android Studio → **Build → Generate Signed Bundle / APK** → AAB  
   o, si configuraste las props de keystore en `local.properties`, `./gradlew :app:assembleRelease`.

4. Play Console → prueba interna → invita testers.

JDK de Gradle: **17 o 21**, no Java 25 (rompe el daemon Kotlin).

## 4) Checklist tribunal / demo

- [ ] CI verde en GitHub Actions
- [ ] `GET /api/health` en la URL pública
- [ ] Front instalable (PWA) contra esa API
- [ ] Login email + (opcional) Google
- [ ] APK/AAB de prueba interna
- [ ] `docs/ARCHITECTURE.md` y este documento

## 5) Qué no hace el CI todavía

El workflow `.github/workflows/ci.yml` solo **testea y construye**. El deploy a PaaS/Play es manual (este documento) hasta que configures secrets del proveedor.
