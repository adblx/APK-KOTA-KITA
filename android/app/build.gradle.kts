import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val apiProperties = Properties().apply {
    val configFile = rootProject.file("api.properties")
    if (configFile.exists()) configFile.inputStream().use { load(it) }
}
val apiBaseUrl = (project.findProperty("API_BASE_URL") as String?)
    ?: apiProperties.getProperty("API_BASE_URL", "")

android {
    namespace = "id.kotakita.controlcenter"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.kotakita.controlcenter"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }

    sourceSets {
        getByName("main") {
            // Gunakan logo yang sama dengan halaman login, tanpa menggandakan file aset.
            assets.srcDirs("../../assets")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
