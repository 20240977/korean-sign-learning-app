import io.gitlab.arturbosch.detekt.Detekt
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    id("com.android.test") version "8.10.1" apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
}
allprojects {
    group = "com.feeling.koreansigns"
    version = "0.1.0"

    tasks.withType<Detekt>().configureEach {
        jvmTarget = "17"
    }
}

val forbiddenDomainImports = listOf(
    "import android.",
    "import androidx.",
    "import dagger.",
    "import javax.inject.",
    "import kotlinx.coroutines.android.",
)

tasks.register<Exec>("verifyContentPack") {
    group = "verification"
    commandLine("node", "tools/verify-content.mjs")
}

tasks.register<Exec>("verifyReleaseContentPack") {
    group = "verification"
    commandLine("node", "tools/verify-content.mjs", "--release")
}

tasks.register<Exec>("testContentVerifier") {
    group = "verification"
    commandLine("node", "--test", "tools/verify-content.test.mjs", "tools/pronunciation-wav.test.mjs")
}

subprojects {
    tasks.configureEach {
        if (name == "preDebugBuild") dependsOn(rootProject.tasks.named("verifyContentPack"))
        if (name == "preBenchmarkBuild") dependsOn(rootProject.tasks.named("verifyContentPack"))
        if (name == "preReleaseBuild") dependsOn(rootProject.tasks.named("verifyReleaseContentPack"))
    }
}

tasks.register("verifyDomainIsolation") {
    group = "verification"
    description = "Fails when the pure Kotlin domain module imports framework code."

    val domainSources = fileTree("core/domain/src") {
        include("**/*.kt")
    }
    inputs.files(domainSources)

    doLast {
        val violations = domainSources.files.flatMap { source ->
            source.readLines().mapIndexedNotNull { index, line ->
                val forbidden = forbiddenDomainImports.firstOrNull { line.trimStart().startsWith(it) }
                forbidden?.let { "${source.relativeTo(projectDir)}:${index + 1}: $line" }
            }
        }
        check(violations.isEmpty()) {
            "Domain isolation violations:\n${violations.joinToString("\n")}"
        }
    }
}

val secretPatterns = mapOf(
    "Google API key" to Regex("AIza[0-9A-Za-z_-]{20,}"),
    "Gemini API token" to Regex("AQ\\.[0-9A-Za-z_-]{20,}"),
    "Typecast API token" to Regex("__plt[0-9A-Za-z_-]{20,}"),
    "Private key" to Regex("BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY"),
)

tasks.register("verifyNoSecrets") {
    group = "verification"
    description = "Fails when Android sources contain a credential-like literal."

    val checkedFiles = fileTree(projectDir) {
        include("**/*.kt", "**/*.kts", "**/*.xml", "**/*.toml", "**/*.properties", "**/*.yml", "**/*.yaml", "**/*.json")
        exclude("**/build/**", "**/.gradle/**", "**/local.properties")
    }
    inputs.files(checkedFiles)

    doLast {
        val violations = checkedFiles.files.flatMap { source ->
            val content = source.readText()
            secretPatterns.mapNotNull { (name, pattern) ->
                if (pattern.containsMatchIn(content)) "$name in ${source.relativeTo(projectDir)}" else null
            }
        }
        check(violations.isEmpty()) {
            "Potential secrets found:\n${violations.joinToString("\n")}"
        }
    }
}

tasks.register("qualityGate") {
    group = "verification"
    description = "Runs Phase 1 architecture, style, lint, security, and unit-test gates."
    dependsOn(
        "verifyDomainIsolation",
        "verifyNoSecrets",
        "testContentVerifier",
        ":core:domain:test",
        ":core:data:testDebugUnitTest",
        ":core:ui:testDebugUnitTest",
        ":app:testDebugUnitTest",
        ":app:compileDebugAndroidTestKotlin",
        ":app:lintDebug",
        ":core:data:lintDebug",
        ":core:ui:lintDebug",
        ":app:detekt",
        ":core:domain:detekt",
        ":core:data:detekt",
        ":core:ui:detekt",
        ":app:ktlintCheck",
        ":core:domain:ktlintCheck",
        ":core:data:ktlintCheck",
        ":core:ui:ktlintCheck",
    )
}
