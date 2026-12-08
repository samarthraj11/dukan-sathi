import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Backend address. Override with apiUrl=... (debug) or releaseApiUrl=... in local.properties.
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
// Debug reaches the server on your computer through `adb reverse tcp:8080 tcp:8080`.
val debugApiUrl = localProperties.getProperty("apiUrl", "http://localhost:8080")
// Placeholder until the backend is hosted.
val releaseApiUrl = localProperties.getProperty("releaseApiUrl", "https://api.invalid")

android {
    namespace = "com.dukaansaathi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dukaansaathi"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_URL", "\"$debugApiUrl\"")
        }
        release {
            buildConfigField("String", "API_URL", "\"$releaseApiUrl\"")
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

    debugImplementation(libs.androidx.compose.ui.tooling)
}
