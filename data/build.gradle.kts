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
    implementation(libs.apollo.normalized.cache.sqlite)
    implementation(libs.kotlinx.coroutines.core)
    implementation(project(":domain"))
    implementation(libs.koin.core)
    implementation(libs.koin.annotations)
    ksp(libs.koin.ksp.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.easy.random)
}

val graphqlSchema = layout.projectDirectory.file("src/main/graphql/schema.graphqls")
if (graphqlSchema.asFile.isFile) {
    apollo {
        service("graphql") {
            packageName.set("com.hilgers.data.graphql")
            schemaFiles.from(graphqlSchema, layout.projectDirectory.file("src/main/graphql/cache.graphqls"))
            plugin("com.apollographql.cache:normalized-cache-apollo-compiler-plugin:${libs.versions.apollo.cache.get()}")
            pluginArgument("com.apollographql.cache.packageName", packageName.get())
        }
    }

    // KSP needs Apollo's generated Kotlin when inspecting this module's bindings.
    android.sourceSets.named("main") {
        kotlin.srcDir(layout.buildDirectory.dir("generated/source/apollo/graphql").get().asFile)
    }
    tasks.matching { it.name.startsWith("ksp") && it.name.endsWith("Kotlin") }.configureEach {
        dependsOn("generateGraphqlApolloSources")
    }
}
