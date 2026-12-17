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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.ui.home.HomeScreen
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Void

@Composable
fun WindhaukApp() {
    var menuOpen by remember { mutableStateOf(false) }
    val menuWidth by animateDpAsState(
        targetValue = if (menuOpen) 252.dp else 0.dp,
        animationSpec = spring(stiffness = 420f),
        label = "menuWidth"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF08080A), Void)))
    ) {
        HomeScreen(onMenu = { menuOpen = true })

        Row(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(menuWidth)
                    .background(Color(0xFF0B0B0E))
            ) {
                if (menuOpen) SideBar()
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
private fun SideBar() {
    val items = listOf(
        "Accueil", "Chat", "Music Studio", "Image Studio",
        "List", "Bibliotheque", "Parametres"
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(horizontal = 20.dp, vertical = 56.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "WINDHAUK",
            color = Ink.copy(alpha = 0.40f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.sp
        )

        Spacer(Modifier.height(22.dp))

        items.forEach { label ->
            Text(
                text = label,
                color = if (label == "Accueil") Ink else Ink.copy(alpha = 0.65f),
                fontSize = 15.sp,
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
            )
        }
    }
}
