import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Backend address. Override with apiUrl=... (debug) or releaseApiUrl=... in local.properties.
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
// Both builds use the hosted backend on Render. To test against the backend on your computer instead, put
// apiUrl=http://localhost:8080 in local.properties: the debug build then forwards the port with adb by itself.
val hostedApiUrl = "https://dukan-sathi-backend.onrender.com"
val debugApiUrl = localProperties.getProperty("apiUrl", hostedApiUrl)
val releaseApiUrl = localProperties.getProperty("releaseApiUrl", hostedApiUrl)

// Release signing. The key and its passwords live outside the project (see keystore.properties in the README),
// so they can never be committed. Without that file the release bundle is built unsigned.
val signingProperties = Properties().apply {
    listOf(rootProject.file("keystore.properties"), file(System.getProperty("user.home") + "/.dukaan-saathi/keystore.properties"))
        .firstOrNull { it.exists() }?.inputStream()?.use(::load)
}

android {
    namespace = "com.dukaansaathi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dukaansaathi"
        minSdk = 24
        targetSdk = 36
        versionCode = 4
        versionName = "0.4"
    }

    signingConfigs {
        if (signingProperties.getProperty("storeFile") != null) {
            create("release") {
                storeFile = file(signingProperties.getProperty("storeFile"))
                storePassword = signingProperties.getProperty("storePassword")
                keyAlias = signingProperties.getProperty("keyAlias")
                keyPassword = signingProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_URL", "\"$debugApiUrl\"")
        }
        release {
            buildConfigField("String", "API_URL", "\"$releaseApiUrl\"")
            // Drops unused code, icons and resources: the install shrinks from about 48 MB to a fraction.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

// Run from Android Studio (or install) and every connected device is pointed at the server on this computer,
// so there is no `adb reverse` to type. It does nothing when apiUrl is not a localhost address.
val adbReverse = tasks.register("adbReverse") {
    group = "install"
    description = "Forwards the debug API port from connected devices to this computer."
    val adb = androidComponents.sdkComponents.adb
    val url = URI(debugApiUrl)
    doLast {
        if (url.host != "localhost" && url.host != "127.0.0.1") return@doLast
        val port = if (url.port == -1) 80 else url.port
        fun run(vararg args: String) = ProcessBuilder(adb.get().asFile.path, *args)
            .redirectErrorStream(true).start().inputStream.bufferedReader().readText()
        val devices = run("devices").lines().drop(1).map { it.split("\t") }.filter { it.size == 2 && it[1] == "device" }.map { it[0] }
        devices.forEach { run("-s", it, "reverse", "tcp:$port", "tcp:$port") }
        logger.lifecycle("adb reverse tcp:$port on ${devices.size} device(s)")
    }
}
// Every way of running the debug app builds this package first.
tasks.configureEach {
    if (name == "packageDebug") finalizedBy(adbReverse)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.orbit.compose)
    implementation(libs.orbit.viewmodel)
    implementation(libs.play.services.auth)
    implementation(libs.play.app.update)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
