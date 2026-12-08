plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    // Mismo paquete base que los clientes de consola (ec.edu.monster)
    namespace = "ec.edu.monster"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ec.edu.monster.cliente_movil_eureka_nube_rest"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // URL del servidor REST: se cambia en gradle.properties (servidor.url)
        val urlServidor = providers.gradleProperty("servidor.url")
            .getOrElse("http://10.0.2.2:8080/WS_EUREKA_NUBE_JAVA_REST/api")
        buildConfigField("String", "URL_SERVIDOR", "\"$urlServidor\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // Mapa de agencias con mosaicos de OpenStreetMap (RF-11, RF-12)
    implementation(libs.osmdroid.android)
    // Lectura del código QR con la cámara (RF-15)
    implementation(libs.zxing.android.embedded)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
