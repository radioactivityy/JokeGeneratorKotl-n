package com.example.jokegenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.jokegenerator.ui.theme.JokeGeneratorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JokeGeneratorTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    JokeGeneratorScreen()
                }
            }
        }
    }
}