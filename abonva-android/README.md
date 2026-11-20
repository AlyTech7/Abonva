# Abonva Android — cómo arrancar

## JDK

Necesitas **JDK 17** para Gradle (no Java 25).

En Android Studio:
1. **File → Settings → Build Tools → Gradle**
2. **Gradle JDK** → elige **17** (Temurin / Oracle)
3. **Sync Project with Gradle Files**
4. Emulador → **▶ Run**

## API

```powershell
cd abonva-api
.\gradlew.bat bootRun
```

Emulador usa `http://10.0.2.2:8080`.

## Login (solo demo / docs)

Credenciales de seed en `DEMO.md` — la app no las muestra en pantalla.

## Build por terminal

```powershell
cd abonva-android
.\gradlew.bat assembleDebug
```

## UI

Diseño Figma Make integrado desde `Abonva-Android-XML.zip` (ViewBinding + Material3 Light / Nocturne Volt híbrido).
Activities: `LoginActivity` → `RegisterActivity` → `MainActivity` + fragments Radar / Subs / Intel / Hogar / Ajustes.
Bottom sheets: plan de choque, añadir suscripción, invitar, copiloto.

Ver `XML_DESIGN_README.md` para el mapeo de layouts.

## Navegación

Tabs: **Radar · Subs · Intel · Hogar · Ajustes**.
