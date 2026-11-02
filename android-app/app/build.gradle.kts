plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.feeling.koreansigns"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.feeling.koreansigns"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        resValue("string", "app_name", "Feeling")
        val pack = rootProject.file("core/data/src/main/assets/content/manifest.json").readText()
        val contentVersion = Regex("\"contentVersion\"\\s*:\\s*(\\d+)").find(pack)!!.groupValues[1]
        buildConfigField("int", "CONTENT_VERSION", contentVersion)

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            if (providers.gradleProperty("deviceTest").isPresent) {
                resValue("string", "app_name", "Feeling test")
            }
            applicationIdSuffix = if (providers.gradleProperty("deviceTest").isPresent) ".uitest" else ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        if (providers.gradleProperty("performanceTests").isPresent) {
            create("benchmark") {
                initWith(getByName("debug"))
                applicationIdSuffix = ".benchmark"
                isDebuggable = false
                signingConfig = signingConfigs.getByName("debug")
                matchingFallbacks += listOf("debug")
                resValue("string", "app_name", "Feeling benchmark")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    jvmToolchain(17)
}

kapt {
    correctErrorTypes = true
}

dependencies {
    constraints {
        implementation("com.google.guava:guava:33.7.2-android") {
            because("Fix CVE-2026-102554 in the transitive Media3 dependency")
        }
    }
    if (providers.gradleProperty("performanceTests").isPresent) {
        add("benchmarkImplementation", "androidx.profileinstaller:profileinstaller:1.4.1")
    }
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:ui"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.coil.compose)
    // Bundled on-device Korean OCR model: works offline, no network or paid API at runtime.
    implementation(libs.mlkit.text.recognition.korean)
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

tasks.register("exportRuntimeDependencies") {
    group = "verification"
    val output = layout.buildDirectory.file("reports/runtime-dependencies.tsv")
    outputs.file(output)
    outputs.upToDateWhen { false }
    doLast {
        val graph = configurations.getByName("debugRuntimeClasspath").incoming.resolutionResult
        check(graph.allDependencies.none { it is org.gradle.api.artifacts.result.UnresolvedDependencyResult }) {
            "Cannot audit an incomplete dependency graph"
        }
        val modules =
            graph.allComponents
                .mapNotNull { it.id as? org.gradle.api.artifacts.component.ModuleComponentIdentifier }
                .distinctBy { "${it.group}:${it.module}:${it.version}" }
                .sortedBy { "${it.group}:${it.module}" }
        output.get().asFile.apply {
            parentFile.mkdirs()
            writeText(modules.joinToString("\n") { "${it.group}:${it.module}\t${it.version}" } + "\n")
        }
    }
}
