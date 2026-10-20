package com.feeling.koreansigns

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.feeling.koreansigns.ui.FeelingApp
import com.feeling.koreansigns.ui.theme.FeelingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FeelingTheme {
                FeelingApp()
            }
        }
    }
}
