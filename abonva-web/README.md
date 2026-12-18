# Abonva Web

Frontend React + Vite de Abonva.

## Variables de entorno

Copia `.env.example` a `.env`. En **producción** (build con `npm run build`), configura antes del build:

| Variable | Producción |
|----------|------------|
| `VITE_API_URL` | **Obligatoria** — URL pública de `abonva-api` |
| `VITE_GOOGLE_CLIENT_ID` | **Obligatoria** si usas inicio de sesión con Google |

Sin `VITE_API_URL` en prod, la app no arranca (evita apuntar por error a `:8080` en el hostname del front).

## PWA

`public/manifest.webmanifest` incluye PNG `192×192` y `512×512` (`icon-*.png`) además del SVG. Para regenerar iconos raster a partir del branding, puedes sustituir esos PNG o ampliar `public/abonva.svg` y exportar desde tu herramienta de diseño.

---

# React + TypeScript + Vite

This template provides a minimal setup to get React working in Vite with HMR and some Oxlint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the Oxlint configuration

If you are developing a production application, we recommend enabling type-aware lint rules by installing `oxlint-tsgolint` and editing `.oxlintrc.json`:

```json
{
  "$schema": "./node_modules/oxlint/configuration_schema.json",
  "plugins": ["react", "typescript", "oxc"],
  "options": {
    "typeAware": true
  },
  "rules": {
    "react/rules-of-hooks": "error",
    "react/only-export-components": ["warn", { "allowConstantExport": true }]
  }
}
```

See the [Oxlint rules documentation](https://oxc.rs/docs/guide/usage/linter/rules) for the full list of rules and categories.
