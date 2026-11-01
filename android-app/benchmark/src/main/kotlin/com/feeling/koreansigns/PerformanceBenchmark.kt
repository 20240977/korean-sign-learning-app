package com.feeling.koreansigns

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

private const val TARGET = "com.feeling.koreansigns.benchmark"

class PerformanceBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    @Test
    fun coldStartupWithBaselineProfile() = benchmark.measureRepeated(
        packageName = TARGET,
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD,
        compilationMode = CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.text("Get started")), 10_000))
    }

    @Test
    fun coldStartup() = benchmark.measureRepeated(
        packageName = TARGET,
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD,
        compilationMode = CompilationMode.None(),
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.text("Get started")), 10_000))
    }

    @Test
    fun tutorialFrames() = benchmark.measureRepeated(
        packageName = TARGET,
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        compilationMode = CompilationMode.None(),
        setupBlock = { killProcess(); pressHome(); startActivityAndWait() },
    ) {
        device.tapText("Skip")
        device.tapText("✕ NOT YET")
        check(device.wait(Until.hasObject(By.desc("Play pronunciation")), 10_000))
    }
}

class BaselineProfileGenerator {
    @get:Rule val profile = BaselineProfileRule()

    @Test
    fun startupAndTutorial() = profile.collect(packageName = TARGET) {
        pressHome()
        startActivityAndWait()
        device.tapText("Skip")
        device.tapText("✓ I KNOW")
        check(device.wait(Until.hasObject(By.desc("Play pronunciation")), 10_000))
    }
}

private fun UiDevice.tapText(text: String) {
    check(wait(Until.hasObject(By.text(text)), 10_000)) { "Missing control: $text" }
    findObject(By.text(text)).click()
    waitForIdle()
}
