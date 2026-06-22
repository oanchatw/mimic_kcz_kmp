import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    // ─── Android ─────────────────────────────────────────────────────
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // ─── iOS ────────────────────────────────────────────────────────
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    // ─── Desktop (Windows / Linux / macOS via JVM) ────────────────────
    jvm("desktop") {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // ─── Web (Wasm) ──────────────────────────────────────────────────
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("composeApp")
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        val desktopMain by getting

        commonMain.dependencies {
            // Compose
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)

            // Lifecycle (multiplatform — works on iOS / web / desktop too)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)

            // Kotlinx
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")

            // DI — Koin
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Navigation — Voyager
            implementation(libs.voyager.navigator)
            implementation(libs.voyager.transitions)
            implementation(libs.voyager.koin)
            implementation(libs.voyager.screenmodel)
            implementation(libs.voyager.bottom.sheet)

            // Networking — Ktor
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.websockets)
            implementation(libs.ktor.serialization.kotlinx.json)

            // Common dependencies that sometimes fail to propagate to Desktop runtime
            implementation(libs.kotlinx.datetime)

            // STOMP — Krossbow
            implementation(libs.krossbow.stomp.core)
            implementation(libs.krossbow.stomp.kxserialization.json)
            implementation(libs.krossbow.websocket.ktor)

            // Persistent storage
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.coroutines)
            implementation(libs.multiplatform.settings.no.arg)

            // Decimal arithmetic
            implementation(libs.bignum)

            // Logging
            implementation(libs.kermit)

            // UUID
            implementation(libs.uuid)

            // Image loading
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)

            // Charts
            implementation(libs.koalaplot.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.krossbow.websocket.sockjs)
            implementation(compose.preview)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.kotlinx.datetime)
            runtimeOnly(libs.kotlinx.datetime)
            implementation(libs.ktor.client.java)
            implementation(libs.krossbow.websocket.sockjs)
            // Jakarta WebSocket dependencies for SockJS on Desktop
            implementation("jakarta.websocket:jakarta.websocket-api:2.1.1")
            implementation("jakarta.websocket:jakarta.websocket-client-api:2.1.1")
            implementation("org.glassfish.tyrus.bundles:tyrus-standalone-client:2.2.2")
            // JCEF WebView for game iframe on desktop.
            implementation(libs.kcef)
        }

        val wasmJsMain by getting
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
    }
}

// ─── Android-specific config ───────────────────────────────────────────
android {
    namespace = "com.kzc.mimic"
    compileSdk = (property("android.compileSdk") as String).toInt()
    defaultConfig {
        applicationId = "com.kzc.mimic"
        minSdk = (property("android.minSdk") as String).toInt()
        targetSdk = (property("android.targetSdk") as String).toInt()
        versionCode = (property("app.versionCode") as String).toInt()
        versionName = property("app.versionName") as String
    }
    sourceSets["main"].apply {
        manifest.srcFile("src/androidMain/AndroidManifest.xml")
        res.srcDirs("src/androidMain/res")
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// ─── Compose Resources — 顯式包名讓 generated `Res` import 路徑可預測 ──────
compose.resources {
    publicResClass = true
    packageOfResClass = "com.kzc.mimic.resources"
    generateResClass = org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration.Auto
}

// ─── Desktop (JVM) packaging — Windows / Linux / macOS ─────────────────
compose.desktop {
    application {
        mainClass = "com.kzc.mimic.MainKt"
        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg,    // macOS
                TargetFormat.Msi,    // Windows
                TargetFormat.Deb,    // Linux
            )
            packageName = "MimicKzc"
            packageVersion = property("app.versionName") as String
            description = "Mimic of kzc-client — casino lobby."
            vendor = "kzc"
            modules("java.naming", "jdk.unsupported")
        }
    }
}
