package com.example.jatrenammapride

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.jatrenammapride.navigation.AppNavigation
import com.example.jatrenammapride.ui.theme.JatreNammaPrideTheme
import android.content.Intent
import android.net.Uri
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            JatreNammaPrideTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFE3F2FD)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFE3F2FD),
                                        Color(0xFFE0F7FA),
                                        Color(0xFFF1F8E9)
                                    )
                                )
                            )
                    ) {

                        AppNavigation()
                    }
                }
            }
        }
    }
}