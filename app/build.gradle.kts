import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val appVersion = Properties().apply {
    val versionFile = layout.projectDirectory.file("version.properties")
    load(providers.fileContents(versionFile).asText.get().reader())
}

android {
    namespace = "com.hilgers"
    compileSdk = 36

    defaultConfig {
        minSdk = 31
        applicationId = "com.hilgers"
        targetSdk = 34
        versionCode = appVersion.getProperty("versionCode").toInt()
        versionName = appVersion.getProperty("versionName")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        // Presentation uses explicit backing fields with Kotlin 2.1.
        freeCompilerArgs.add("-XXLanguage:+ExplicitBackingFields")
    }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":presentation"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
}
