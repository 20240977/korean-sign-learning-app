package com.feeling.koreansigns

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feeling.koreansigns.core.ui.FeelingTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: FeelingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle =
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                ),
            navigationBarStyle =
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                ),
        )
        setContent {
            val state = viewModel.state.collectAsStateWithLifecycle().value
            LaunchedEffect(state.ready) {
                if (state.ready) {
                    reportFullyDrawn()
                    if (BuildConfig.DEBUG) {
                        android.util.Log.i(
                            "FeelingPerformance",
                            "ready_ms=${android.os.SystemClock.elapsedRealtime() - FeelingApplication.startedAtMillis}",
                        )
                    }
                }
            }
            FeelingTheme {
                FeelingApp(state, viewModel)
            }
        }
    }

    override fun onStop() {
        viewModel.stopAudio()
        super.onStop()
    }
}
