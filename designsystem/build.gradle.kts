import com.android.build.api.variant.HostTestBuilder
import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.paparazzi)
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.hilgers.designsystem"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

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

androidComponents {
    beforeVariants(selector().withBuildType("release")) { variant ->
        variant.hostTests.getValue(HostTestBuilder.UNIT_TEST_TYPE).enable = true
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.preview)
    implementation(libs.coil.compose)
    debugImplementation(libs.androidx.compose.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.coil.test)
}

val unitTestsOnly = providers.gradleProperty("unitTestsOnly").orNull == "true"

tasks.withType<Test>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
    if (unitTestsOnly) {
        exclude("**/*SnapshotTest.class", "**/*SnapshotTest\$*.class")
        failOnNoDiscoveredTests.set(false)
    }
}
