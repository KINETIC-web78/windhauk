package dev.windhauk.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.data.Store
import dev.windhauk.ui.chat.ChatScreen
import dev.windhauk.ui.home.HomeScreen
import dev.windhauk.ui.image.ImageScreen
import dev.windhauk.ui.library.LibraryScreen
import dev.windhauk.ui.music.MusicScreen
import dev.windhauk.ui.nav.Destination
import dev.windhauk.ui.settings.SettingsScreen
import dev.windhauk.ui.tasks.ListScreen
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import dev.windhauk.ui.theme.Void

@Composable
fun WindhaukApp() {
    val context = LocalContext.current
    val store = remember { Store(context) }
    var destination by remember { mutableStateOf(Destination.Home) }
    var menuOpen by remember { mutableStateOf(false) }

    val menuWidth by animateDpAsState(
        targetValue = if (menuOpen) 264.dp else 0.dp,
        animationSpec = spring(stiffness = 420f),
        label = "menuWidth"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF08080A), Void)))
    ) {
        when (destination) {
            Destination.Home -> HomeScreen(
                onNavigate = { destination = it },
                onMenu = { menuOpen = true }
            )
            Destination.Chat -> ChatScreen(
                store = store,
                onMenu = { menuOpen = true },
                onOpenSettings = { destination = Destination.Settings }
            )
            Destination.Music -> MusicScreen(
                store = store,
                onMenu = { menuOpen = true }
            )
            Destination.Image -> ImageScreen(
                store = store,
                onMenu = { menuOpen = true },
                onOpenSettings = { destination = Destination.Settings }
            )
            Destination.Library -> LibraryScreen(
                store = store,
                onMenu = { menuOpen = true },
                onOpenChat = { destination = Destination.Chat }
            )
            Destination.Tasks -> ListScreen(
                store = store,
                onMenu = { menuOpen = true }
            )
            Destination.Settings -> SettingsScreen(
                store = store,
                onMenu = { menuOpen = true }
            )
            else -> ModulePlaceholder(
                destination = destination,
                onMenu = { menuOpen = true }
            )
        }

        Row(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(menuWidth)
                    .background(Color(0xFF0B0B0E))
            ) {
                if (menuOpen) {
                    SideBar(
                        current = destination,
                        onSelect = {
                            destination = it
                            menuOpen = false
                        }
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = menuOpen) { menuOpen = false }
            )
        }
    }
}

@Composable
private fun SideBar(current: Destination, onSelect: (Destination) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(horizontal = Space.l, vertical = Space.xxl),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "WINDHAUK",
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(Space.l))

        Destination.entries.forEach { item ->
            Text(
                text = item.label,
                color = if (item == current) Ink else Ink.copy(alpha = Alpha.secondary),
                fontSize = Type.body,
                modifier = Modifier
                    .clickable { onSelect(item) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun ModulePlaceholder(destination: Destination, onMenu: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(destination.label, color = Ink, fontSize = Type.title, fontWeight = FontWeight.Light)
            Text(
                "Menu",
                color = Ink.copy(alpha = Alpha.secondary),
                fontSize = Type.caption,
                modifier = Modifier
                    .clickable(onClick = onMenu)
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(Space.m))

        Text(
            "Module en cours de construction.",
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.body
        )
    }
}
