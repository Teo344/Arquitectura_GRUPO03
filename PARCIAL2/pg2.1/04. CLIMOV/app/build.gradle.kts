plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ec.edu.monster"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        applicationId = "ec.edu.monster.ticketpremium.pg21"
        // 26: java.time (Instant, LocalDateTime) igual que los modelos del cliente web
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // URL del servidor RESTful: se cambia en gradle.properties (servidor.url)
        val urlServidor = providers.gradleProperty("servidor.url")
            .getOrElse("http://10.0.2.2:8080/WS_TICKETPREMIUM_JAVA_REST/api")
        buildConfigField("String", "URL_SERVIDOR", "\"$urlServidor\"")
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
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // JSON de los servicios RESTful
    implementation(libs.gson)
    // Mashup del mapa: mosaicos de OpenStreetMap
    implementation(libs.osmdroid.android)
    // Mashup de pagos QR: lector con la cámara
    implementation(libs.zxing.android.embedded)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
