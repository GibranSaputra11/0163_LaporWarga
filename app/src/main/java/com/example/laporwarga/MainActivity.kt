package com.example.laporwarga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.laporwarga.ui.theme.LaporWargaTheme
import com.example.laporwarga.uicontroller.LaporWargaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaporWargaTheme {
                LaporWargaApp()
            }
        }
    }
}
