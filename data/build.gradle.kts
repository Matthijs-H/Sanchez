plugins {
    alias(libs.plugins.apollo)
    id("com.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hilgers.data"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 31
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
    implementation(libs.apollo.runtime)
    implementation(project(":domain"))
    implementation(libs.koin.core)
    implementation(libs.koin.annotations)
    ksp(libs.koin.ksp.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.easy.random)
    testImplementation(libs.kotlinx.coroutines.core)
}

val graphqlSchema = layout.projectDirectory.file("src/main/graphql/schema.graphqls")
if (graphqlSchema.asFile.isFile) {
    apollo {
        service("graphql") {
            packageName.set("com.hilgers.data.graphql")
            schemaFiles.from(graphqlSchema)
        }
    }
}
