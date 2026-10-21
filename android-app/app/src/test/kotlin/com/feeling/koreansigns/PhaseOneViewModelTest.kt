package com.feeling.koreansigns

import com.feeling.koreansigns.core.domain.AppConfiguration
import com.feeling.koreansigns.core.domain.AppConfigurationPort
import org.junit.Assert.assertEquals
import org.junit.Test

class PhaseOneViewModelTest {
    @Test
    fun `maps injected configuration to UI state`() {
        val fakePort =
            AppConfigurationPort {
                AppConfiguration(
                    displayName = "Test Feeling",
                    contentVersion = "test",
                )
            }

        val viewModel = PhaseOneViewModel(fakePort)

        assertEquals("Test Feeling", viewModel.uiState.appName)
        assertEquals("Phase 1 foundation ready", viewModel.uiState.status)
    }
}
