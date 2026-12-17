package dev.windhauk.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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

    val menuWidth by animateDpAsState(
        targetValue = if (menuOpen) 272.dp else 0.dp,
        animationSpec = spring(stiffness = 420f),
        label = "menuWidth"
    )

    Box(Modifier.fillMaxSize()) {
        Ambient()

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
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { menuOpen = false }
            )
        }

        Row(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(menuWidth)
            ) {
                if (menuWidth > 0.dp) {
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
    }
}

@Composable
private fun Ambient() {
    val transition = rememberInfiniteTransition(label = "ambient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phase"
    )

    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0B0D14), Color(0xFF050506), Color(0xFF000000))
            )
        )
        val glow = size.maxDimension * 0.95f
        val top = Offset(
            size.width * (0.18f + 0.24f * phase),
            size.height * (0.14f + 0.05f * phase)
        )
        val bottom = Offset(
            size.width * (0.86f - 0.26f * phase),
            size.height * (0.76f - 0.08f * phase)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x33406EFF), Color(0x00000000)),
                center = top,
                radius = glow
            ),
            radius = glow,
            center = top
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x1F7FB0FF), Color(0x00000000)),
                center = bottom,
                radius = glow * 0.8f
            ),
            radius = glow * 0.8f,
            center = bottom
        )
    }
}

@Composable
private fun SideBar(current: Destination, onSelect: (Destination) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(Color(0xF20A0B0F))
            .padding(horizontal = Space.l, vertical = Space.xxl),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        WinSphere(
            diameter = 46.dp,
            expression = WinExpression.Happy,
            animate = false
        )

        Spacer(Modifier.height(Space.m))

        Text(
            text = "WINDHAUK",
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(Space.l))

        Destination.entries.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(item) }
                    .padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(if (item == current) 18.dp else 6.dp)
                        .height(1.dp)
                        .background(if (item == current) Ink else Ink.copy(alpha = 0.16f))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = item.label,
                    color = if (item == current) Ink else Ink.copy(alpha = Alpha.secondary),
                    fontSize = Type.body
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "0.2.0",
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
