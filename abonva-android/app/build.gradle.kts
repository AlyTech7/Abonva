plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val abonvaApiUrlDebug = run {
    var url = "http://10.0.2.2:8080/"
    val f = rootProject.file("local.properties")
    if (f.exists()) {
        f.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("abonva.api.url=")) {
                url = trimmed.substringAfter("=").trim().trim('"')
            }
        }
    }
    if (url.endsWith("/")) url else "$url/"
}

val abonvaApiUrlRelease = run {
    var url = "https://api.abonva.app/"
    val f = rootProject.file("local.properties")
    if (f.exists()) {
        f.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("abonva.api.url.release=")) {
                url = trimmed.substringAfter("=").trim().trim('"')
            }
        }
    }
    if (url.endsWith("/")) url else "$url/"
}

/** Client ID tipo *Web* de Google Cloud (se usa como serverClientId en Credential Manager). */
val abonvaGoogleWebClientId = run {
    var id = ""
    val f = rootProject.file("local.properties")
    if (f.exists()) {
        f.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("abonva.google.web.client.id=")) {
                id = trimmed.substringAfter("=").trim().trim('"')
            }
        }
    }
    id
}

fun localProp(key: String): String? {
    val f = rootProject.file("local.properties")
    if (!f.exists()) return null
    f.readLines().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.startsWith("$key=")) {
            return trimmed.substringAfter("=").trim().trim('"')
        }
    }
    return null
}

android {
    namespace = "com.abonva.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.abonva.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    val ksPath = localProp("abonva.keystore.path")
    val ksPass = localProp("abonva.keystore.password")
    val keyAlias = localProp("abonva.key.alias")
    val keyPass = localProp("abonva.key.password")
    val hasReleaseSigning =
        !ksPath.isNullOrBlank() && !ksPass.isNullOrBlank() && !keyAlias.isNullOrBlank() && !keyPass.isNullOrBlank()

    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = file(ksPath!!)
                storePassword = ksPass
                this.keyAlias = keyAlias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        debug {
            // Emulador / LAN: abonva.api.url en local.properties
            buildConfigField("String", "BASE_URL", "\"$abonvaApiUrlDebug\"")
            buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$abonvaGoogleWebClientId\"")
        }
        release {
            // Producción: https por defecto; override con abonva.api.url.release
            buildConfigField("String", "BASE_URL", "\"$abonvaApiUrlRelease\"")
            buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$abonvaGoogleWebClientId\"")
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.9")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.9")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
}
