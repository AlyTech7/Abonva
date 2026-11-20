# Abonva Android XML export

Paquete de interfaz nativa para trasladar el diseño de Abonva a un proyecto Android basado en Views y XML.

## Instalación

1. Copia el contenido de `app/src/main/res/` sobre la misma carpeta del proyecto Android.
2. Conserva los paquetes Kotlin existentes y conecta cada layout desde su Activity o Fragment.
3. Verifica que `app/build.gradle.kts` incluya:

```kotlin
implementation("androidx.constraintlayout:constraintlayout:2.2.1")
implementation("androidx.recyclerview:recyclerview:1.4.0")
implementation("androidx.navigation:navigation-fragment-ktx:2.8.9")
implementation("androidx.navigation:navigation-ui-ktx:2.8.9")
implementation("com.google.android.material:material:1.12.0")
```

4. Activa ViewBinding:

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

## Mapeo

| Layout                       | Destino             |
| ---------------------------- | ------------------- |
| `activity_login.xml`         | `LoginActivity`     |
| `activity_register.xml`      | Registro            |
| `activity_main.xml`          | `MainActivity`      |
| `fragment_radar.xml`         | Radar               |
| `fragment_subs.xml`          | Suscripciones       |
| `fragment_intel.xml`         | Intel               |
| `fragment_hogar.xml`         | Hogar               |
| `fragment_settings.xml`      | Ajustes             |
| `sheet_plan.xml`             | Plan de choque      |
| `sheet_add_subscription.xml` | Alta de suscripción |

Los iconos principales están incluidos como vectores Android. Para máxima fidelidad tipográfica, añade Manrope, Syne y JetBrains Mono a `res/font` y sustituye las familias de sistema definidas en `styles.xml`.

## Ver la demostración XML

No necesitas ejecutar el backend ni escribir Kotlin para inspeccionar el diseño:

1. Copia `app/src/main/res` al proyecto Android.
2. En Android Studio abre, por ejemplo, `res/layout/fragment_radar.xml`.
3. Selecciona **Design** o **Split** en la parte superior derecha del editor.
4. Elige un dispositivo Pixel con un ancho cercano a 390 dp.
5. Usa el selector de archivos para revisar Login, Registro, Radar, Subs, Intel, Hogar, Ajustes y los bottom sheets.

Los fragments contienen `tools:showIn="@layout/activity_main"` y los `RecyclerView` contienen `tools:listitem` y `tools:itemCount`. Por eso Android Studio muestra datos de demostración en las listas sin afectar a la aplicación en tiempo de ejecución.
