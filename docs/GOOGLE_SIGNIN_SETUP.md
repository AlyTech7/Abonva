# Google Sign-In — Abonva

Código listo en API + Web + Android. Falta solo crear credenciales en Google Cloud y pegar los Client IDs.

## 1. Google Cloud Console

1. Entra en https://console.cloud.google.com/
2. Crea un proyecto (o usa uno) → **APIs y servicios** → **Pantalla de consentimiento OAuth**
   - Tipo: Externo (o Interno si es Workspace)
   - App: Abonva · email de soporte el tuyo
   - Escopes: `email`, `profile`, `openid`
   - Añade tu email como usuario de prueba (mientras esté en Testing)
3. **Credenciales** → **Crear credenciales** → **ID de cliente de OAuth**

### A) Cliente Web

- Tipo: **Aplicación web**
- Orígenes JS autorizados:
  - `http://localhost:5173`
  - `http://127.0.0.1:5173`
- URI de redirección (si pide): `http://localhost:5173`
- Copia el **Client ID** (`….apps.googleusercontent.com`)

### B) Cliente Android

- Tipo: **Android**
- Nombre de paquete: `com.abonva.app`
- SHA-1 de depuración (PowerShell en la carpeta del proyecto Android):

```powershell
keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Copia el SHA-1 y pégalo en la consola. Guarda.

> En Android, Credential Manager usa el **Client ID Web** como `serverClientId`. El cliente Android hace falta para que Google acepte la app (paquete + SHA-1).

## 2. Pegar IDs en el proyecto

### API (`abonva-api`)

En `application-local.properties` o variable de entorno:

```properties
abonva.google.client-ids=TU_WEB_CLIENT_ID,TU_ANDROID_CLIENT_ID
```

(El Android Client ID también es `….apps.googleusercontent.com`. Puedes poner solo el Web al principio; lo importante es que el `aud` del ID token coincida. Con Credential Manager el `aud` suele ser el **Web** client ID.)

Recomendado para empezar:

```properties
abonva.google.client-ids=SOLO_TU_WEB_CLIENT_ID
```

### Web (`abonva-web`)

Crea `.env` (o `.env.local`):

```env
VITE_API_URL=http://localhost:8080
VITE_GOOGLE_CLIENT_ID=TU_WEB_CLIENT_ID
```

Reinicia `npm run dev`.

### Android (`abonva-android/local.properties`)

```properties
abonva.google.web.client.id=TU_WEB_CLIENT_ID
```

(Sync Gradle / rebuild.)

## 3. Probar

1. API con perfil `local,demo`
2. Web → login → **Continuar con Google**
3. Android (emulador con Play Services + cuenta Google) → botón Google

Si falla:

| Mensaje | Qué mirar |
|---------|-----------|
| Google Sign-In no configurado | `abonva.google.client-ids` vacío en API |
| Token de Google inválido | Client ID Web distinto entre app y API |
| Falta VITE_GOOGLE_CLIENT_ID | `.env` web |
| Falta abonva.google.web.client.id | `local.properties` Android |
| Error 10 / developer | SHA-1 / package name del cliente Android |

## Flujo técnico

```
Google → idToken → POST /api/auth/google → verifica firma/aud/email
→ crea o reutiliza user → JWT Abonva (igual que login email)
```
