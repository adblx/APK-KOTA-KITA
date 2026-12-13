import java.util.Properties
import java.io.File
import java.net.URL
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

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


// Dashboard media is downloaded at build time and bundled into res/drawable-nodpi.
// The installed APK never requests icon or silhouette URLs at runtime.
val prepareDashboardAssets = tasks.register("prepareDashboardAssets") {
    val drawableDir = layout.projectDirectory.dir("src/main/res/drawable-nodpi").asFile
    val valuesDir = layout.projectDirectory.dir("src/main/res/values").asFile
    val adaptiveDir = layout.projectDirectory.dir("src/main/res/mipmap-anydpi-v26").asFile

    outputs.dir(drawableDir)
    outputs.dir(valuesDir)
    outputs.dir(adaptiveDir)

    doLast {
        drawableDir.mkdirs()
        valuesDir.mkdirs()
        adaptiveDir.mkdirs()

        val media = mapOf(
            "canva_city_silhouette.png" to "https://media-public.canva.com/9B3nw/MAFO2F9B3nw/1/t.png",
            "nav_home.png" to "https://media-public.canva.com/jwU34/MAFAf2jwU34/1/t.png",
            "nav_bell.png" to "https://media-public.canva.com/davTY/MAEtzidavTY/1/t.png",
            "nav_settings.png" to "https://media-public.canva.com/XrSHo/MAEF7qXrSHo/1/t.png",
            "nav_profile.png" to "https://media-public.canva.com/2Q3HY/MAFDfd2Q3HY/1/t.png"
        )

        File(drawableDir, "ic_chevron_down.xml").writeText(
            """<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="12dp" android:height="8dp" android:viewportWidth="12" android:viewportHeight="8"><path android:fillColor="#FFFFFFFF" android:pathData="M1,1 L6,6 L11,1 L12,2 L6,8 L0,2 Z"/></vector>"""
        )

        media.forEach { (fileName, mediaUrl) ->
            val target = File(drawableDir, fileName)
            if (!target.exists() || target.length() < 100L) {
                val connection = URL(mediaUrl).openConnection()
                connection.connectTimeout = 15000
                connection.readTimeout = 20000
                connection.getInputStream().use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            check(target.length() >= 100L) { "Dashboard asset download failed: $fileName" }
            check(ImageIO.read(target) != null) { "Invalid dashboard image: $fileName" }
        }

        val sourceLogo = rootProject.file("../assets/app_icon.png")
        check(sourceLogo.exists()) { "Missing assets/app_icon.png" }
        val source = ImageIO.read(sourceLogo)
        val canvas = BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB)
        val graphics = canvas.createGraphics()
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val scale = minOf(720.0 / source.width, 720.0 / source.height)
        val width = (source.width * scale).toInt()
        val height = (source.height * scale).toInt()
        graphics.drawImage(source, (1024 - width) / 2, (1024 - height) / 2, width, height, null)
        graphics.dispose()
        ImageIO.write(canvas, "png", File(drawableDir, "ic_launcher_foreground.png"))

        File(valuesDir, "ic_launcher_colors.xml").writeText(
            """<resources><color name="ic_launcher_background">#484766</color></resources>"""
        )
        val adaptiveXml = """<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android"><background android:drawable="@color/ic_launcher_background"/><foreground android:drawable="@drawable/ic_launcher_foreground"/></adaptive-icon>"""
        File(adaptiveDir, "ic_launcher.xml").writeText(adaptiveXml)
        File(adaptiveDir, "ic_launcher_round.xml").writeText(adaptiveXml)
    }
}

tasks.configureEach {
    if (name == "preBuild") dependsOn(prepareDashboardAssets)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
