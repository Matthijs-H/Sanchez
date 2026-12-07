import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.paparazzi)
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.hilgers.designsystem"
    compileSdk = 36

    defaultConfig {
        minSdk = 31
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
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.preview)
    debugImplementation(libs.androidx.compose.tooling)
    testImplementation(libs.junit)
}

val unitTestsOnly = providers.gradleProperty("unitTestsOnly").orNull == "true"

tasks.withType<Test>().configureEach {
    if (unitTestsOnly) {
        exclude("**/*SnapshotTest.class", "**/*SnapshotTest\$*.class")
    }
}
