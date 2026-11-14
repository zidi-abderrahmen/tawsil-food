package com.ia.tawsilfood.delivery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.delivery.ui.theme.TawsilFoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TawsilFoodTheme {
                AuthFlow(appName = "TawsilFood Livreur", expectedRole = "DELIVERY")
            }
        }
    }
}