package com.heartbeat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.heartbeat.app.ui.screens.HeartBeatScreen
import com.heartbeat.app.ui.theme.HeartBeatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HeartBeatTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = HeartBeatTheme.colors.background
                ) {
                    HeartBeatScreen()
                }
            }
        }
    }
}
