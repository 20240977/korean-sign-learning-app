package com.feeling.koreansigns

import androidx.lifecycle.ViewModel
import com.feeling.koreansigns.core.domain.AppConfigurationPort
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class PhaseOneUiState(
    val appName: String,
    val status: String,
)

@HiltViewModel
class PhaseOneViewModel
    @Inject
    constructor(
        appConfigurationPort: AppConfigurationPort,
    ) : ViewModel() {
        private val configuration = appConfigurationPort.load()

        val uiState =
            PhaseOneUiState(
                appName = configuration.displayName,
                status = "Phase 1 foundation ready",
            )
    }
