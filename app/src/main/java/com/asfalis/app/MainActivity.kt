package com.asfalis.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import com.asfalis.app.ui.navigation.AsfalisApp
import com.asfalis.app.ui.theme.AsfalisTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AsfalisTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AsfalisApp()
                }
            }
        }
    }
}
