# Publicar Valo

## API (URL real)

1. Postgres (Neon) + secretos: `VALO_DB_*`, `VALO_JWT_SECRET`.
2. Despliega con el `valo-api/Dockerfile` en Railway / Render / Fly.io.
3. Perfil `prod` → `ddl-auto=validate` + Flyway V1/V2.
4. Health: `https://TU_DOMINIO/api/health` · Swagger: `/swagger-ui.html`

## Web (PWA instalable)

```bash
cd valo-web && npm ci && npm run build
```

Sube `dist/` a Netlify / Vercel / Cloudflare Pages. El `manifest.webmanifest` + `sw.js` permiten «Instalar app» desde el navegador.

## Android · prueba interna Play

1. `cd valo-android` → `valo.api.url.release=https://TU_API/` en `local.properties`.
2. Genera AAB firmado en Android Studio (Build → Generate Signed Bundle).
3. Play Console → prueba interna → sube el AAB e invita testers.

## Checklist tribunal

- [ ] Badge CI verde en README
- [ ] Swagger en vivo
- [ ] Informe Jacoco (`valo-api/build/reports/jacoco/test/html`)
- [ ] `docs/ARCHITECTURE.md`
- [ ] `npm test` en web
