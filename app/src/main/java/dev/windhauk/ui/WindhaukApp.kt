package dev.windhauk.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import dev.windhauk.data.Store
import dev.windhauk.notify.Notifications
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
import dev.windhauk.ui.win.WinExpression
import dev.windhauk.ui.win.WinSphere
import dev.windhauk.widget.WinWidgetProvider

@Composable
fun WindhaukApp(initialDestination: String? = null) {
    val context = LocalContext.current
    val store = remember { Store(context) }
    var destination by remember { mutableStateOf(routeOf(initialDestination)) }
    var menuOpen by remember { mutableStateOf(false) }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        Notifications.channel(context)
        WinWidgetProvider.refreshAll(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(initialDestination) {
        if (initialDestination != null) destination = routeOf(initialDestination)
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {

        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 22 })
                    .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -it / 34 })
            },
            label = "screens"
        ) { current ->
            when (current) {
                Destination.Home -> HomeScreen(
                    store = store,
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
            }
        }

        if (menuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f))
                    .clickable { menuOpen = false }
            )
        }

        AnimatedVisibility(
            visible = menuOpen,
            enter = slideInHorizontally(tween(280)) { -it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(160)),
            modifier = Modifier.fillMaxHeight()
        ) {
            SideBar(
                current = destination,
                onSelect = {
                    destination = it
                    menuOpen = false
                }
            )
        }
    }
}

@Composable
private fun SideBar(current: Destination, onSelect: (Destination) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(304.dp)
            .background(Color(0xFF07080B))
            .padding(horizontal = Space.l, vertical = Space.xxl),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        WinSphere(
            diameter = 56.dp,
            expression = WinExpression.Happy,
            animate = false
        )

        Spacer(Modifier.height(Space.m))

        Text(
            text = "WINDHAUK",
            color = Ink.copy(alpha = 0.52f),
            fontSize = Type.micro,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.2.sp
        )

        Spacer(Modifier.height(Space.l))

        Destination.entries.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(item) }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(if (item == current) 22.dp else 6.dp)
                        .height(1.dp)
                        .background(if (item == current) Ink else Ink.copy(alpha = 0.16f))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = item.label,
                    color = if (item == current) Ink else Ink.copy(alpha = Alpha.secondary),
                    fontSize = 18.sp,
                    fontWeight = if (item == current) FontWeight.Medium else FontWeight.Normal
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "0.4.0",
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro
        )
    }
}

private fun routeOf(value: String?): Destination = when (value) {
    "chat" -> Destination.Chat
    "music" -> Destination.Music
    "image" -> Destination.Image
    "tasks" -> Destination.Tasks
    "library" -> Destination.Library
    "settings" -> Destination.Settings
    else -> Destination.Home
}
