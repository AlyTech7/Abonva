# VALO Android — cómo arrancar

## Importante (JDK)

Este proyecto **necesita JDK 17** para Gradle (no Java 25).

Ya está configurado en `gradle.properties`:

```
org.gradle.java.home=C:/Users/Alumno DAM/Desktop/Valo/.tools/jdk-17.0.20.1+1
```

En Android Studio:
1. **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**
2. **Gradle JDK** → elige **17** (Temurin / jdk-17.0.20.1+1)
3. **File → Sync Project with Gradle Files**
4. Arriba: **app** + emulador → **▶ Run**

Si aparece el aviso de "Incompatible Gradle JVM", pulsa:
**Apply compatible Gradle JDK configuration and sync**
o cambia manualmente a JDK 17.

## API

```powershell
# Si ya responde UP, no la vuelvas a arrancar
# http://localhost:8080/api/health

cd "C:\Users\Alumno DAM\Desktop\Valo\valo-api"
.\gradlew.bat bootRun
```

Emulador usa `http://10.0.2.2:8080`

## Login

- `demo@valo.app` / `valo1234`

## Build por terminal

```powershell
$env:JAVA_HOME = "C:\Users\Alumno DAM\Desktop\Valo\.tools\jdk-17.0.20.1+1"
cd "C:\Users\Alumno DAM\Desktop\Valo\valo-android"
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.valo.app/.MainActivity
```
