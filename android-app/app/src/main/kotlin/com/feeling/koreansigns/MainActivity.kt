package com.feeling.koreansigns

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feeling.koreansigns.core.ui.FeelingTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: FeelingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FeelingTheme {
                FeelingApp(viewModel.state.collectAsStateWithLifecycle().value, viewModel)
            }
        }
    }

    override fun onStop() {
        viewModel.stopAudio()
        super.onStop()
    }
}
