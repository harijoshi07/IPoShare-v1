package com.example.iposhare_v1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.iposhare_v1.ui.navigation.IpoShareApp
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IpoSharev1Theme {
                IpoShareApp()
            }
        }
    }
}
