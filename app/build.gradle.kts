import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Lê as configurações locais de serviços (arquivo ignorado pelo Git).
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val geminiApiKey: String = localProperties.getProperty("GEMINI_API_KEY", "")

fun localBuildString(name: String): String {
    val value = localProperties.getProperty(name, "").trim()
    return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

android {
    namespace = "br.com.sobrouoque"
    compileSdk = 35

    defaultConfig {
        applicationId = "br.com.sobrouoque"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
        buildConfigField("String", "MICROSOFT_SPEECH_KEY", "\"\"")
        buildConfigField("String", "MICROSOFT_SPEECH_REGION", "\"\"")
    }

    buildTypes {
        debug {
            buildConfigField("String", "MICROSOFT_SPEECH_KEY", localBuildString("MICROSOFT_SPEECH_KEY"))
            buildConfigField("String", "MICROSOFT_SPEECH_REGION", localBuildString("MICROSOFT_SPEECH_REGION"))
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)

    // Navegação
    implementation(libs.androidx.navigation.compose)

    // Google Gemini (Generative AI SDK)
    implementation(libs.google.generativeai)

    // Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Coil (carregamento de imagens)
    implementation(libs.coil.compose)

    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
