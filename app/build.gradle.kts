import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Token de leitura do TMDB (opcional). Fica FORA do Git: ~/.gradle/gradle.properties, variável de ambiente
// ORG_GRADLE_PROJECT_TMDB_READ_TOKEN / TMDB_READ_TOKEN, ou local.properties. Sem token => catálogo mock.
// AVISO: o token vai para o BuildConfig do APK e, portanto, é extraível (ver docs/adr/ADR-009).
val tmdbToken: String = (project.findProperty("TMDB_READ_TOKEN") as String?)
    ?: System.getenv("TMDB_READ_TOKEN")
    ?: Properties().also { p -> rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(p::load) }
        .getProperty("TMDB_READ_TOKEN")
    ?: ""
require(tmdbToken.matches(Regex("[A-Za-z0-9._~-]*"))) { "Formato inválido para o token de leitura do TMDB." }

android {
    namespace = "br.nexo.media"
    compileSdk = 35

    defaultConfig {
        applicationId = "br.nexo.media"
        minSdk = 28
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "TMDB_READ_TOKEN", "\"$tmdbToken\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        release { isMinifyEnabled = false } // MVP entrega só APK debug; minificação fica para F7
    }

    lint { warningsAsErrors = false }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":providers:demo"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.tv.material)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)

    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.ui)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.okhttp)
    implementation(libs.serialization.json)
    implementation(libs.coil.compose)

    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
    debugImplementation(libs.compose.ui.test.manifest)
}
