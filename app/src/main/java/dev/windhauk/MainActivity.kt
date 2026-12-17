package dev.windhauk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.windhauk.ui.WindhaukApp
import dev.windhauk.ui.theme.WindhaukTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WindhaukTheme {
                WindhaukApp()
            }
        }
    }
}
