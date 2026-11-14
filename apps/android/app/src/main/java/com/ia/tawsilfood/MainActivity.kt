package com.ia.tawsilfood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.ui.theme.TawsilFoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TawsilFoodTheme {
                AuthFlow(appName = "TawsilFood Client", expectedRole = "CLIENT")
            }
        }
    }
}