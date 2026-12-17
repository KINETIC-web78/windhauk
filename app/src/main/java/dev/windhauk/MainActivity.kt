package dev.windhauk

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.windhauk.data.AppState
import dev.windhauk.notify.Notifications
import dev.windhauk.ui.WindhaukApp
import dev.windhauk.ui.theme.WindhaukTheme

class MainActivity : ComponentActivity() {

    private var requested by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Notifications.channel(this)
        requested = intent?.getStringExtra(EXTRA_DESTINATION)
        setContent {
            WindhaukTheme {
                WindhaukApp(initialDestination = requested)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        requested = intent.getStringExtra(EXTRA_DESTINATION)
    }

    override fun onResume() {
        super.onResume()
        AppState.foreground = true
    }

    override fun onPause() {
        AppState.foreground = false
        super.onPause()
    }

    companion object {
        const val EXTRA_DESTINATION = "dev.windhauk.extra.DESTINATION"
    }
}
