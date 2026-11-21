import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties().apply {
    val propertiesFile = rootProject.file("local.properties")
    if (propertiesFile.exists()) {
        propertiesFile.inputStream().use { load(it) }
    }
}

fun String.toBuildConfigString(): String =
    "\"${replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "com.ia.tawsilfood.auth"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 29
        buildConfigField(
            "String",
            "SUPABASE_URL",
            localProperties.getProperty("supabase.url", "").toBuildConfigString(),
        )
        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            localProperties.getProperty("supabase.anonKey", "").toBuildConfigString(),
        )
        buildConfigField(
            "String",
            "SUPABASE_AUTH_REDIRECT_URL",
            localProperties.getProperty("supabase.authRedirectUrl", "").toBuildConfigString(),
        )
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.supabase.bom))
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.supabase.auth)
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.realtime)
    implementation(libs.firebase.messaging)
    implementation(libs.ktor.client.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
