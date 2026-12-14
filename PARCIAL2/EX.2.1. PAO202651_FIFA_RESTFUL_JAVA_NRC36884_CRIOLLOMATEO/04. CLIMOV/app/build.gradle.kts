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
        applicationId = "ec.edu.monster.ticketpremium"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // URL de la API REST (incluye /api/v1): se cambia en gradle.properties (servidor.url)
        val urlServidor = providers.gradleProperty("servidor.url")
            .getOrElse("http://10.0.2.2:8080/WS_TICKETPREMIUM_JAVA_REST/api/v1")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // JSON a los records del modelo, igual que los clientes de consola, escritorio y web
    implementation(libs.gson)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
